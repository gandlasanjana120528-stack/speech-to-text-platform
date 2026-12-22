package com.stt.speech;
import com.fasterxml.jackson.databind.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.nio.file.*;
import java.util.concurrent.TimeUnit;
@Service
public class WhisperService implements SpeechRecognizer {
  @Value("${whisper.python}") String python;
  @Value("${whisper.script}") String script;
  @Value("${whisper.model}") String model;
  @Value("${whisper.timeout-minutes}") long timeout;
  public Result transcribe(Path audio) throws Exception {
    // Output goes to files so a full pipe buffer can never freeze the process
    Path out=Files.createTempFile("stt",".json"), err=Files.createTempFile("stt",".log");
    try {
      ProcessBuilder pb=new ProcessBuilder(python,script,audio.toString(),model)
          .redirectOutput(out.toFile()).redirectError(err.toFile());
      pb.environment().put("PYTHONIOENCODING","utf-8");
      Process p=pb.start();
      if(!p.waitFor(timeout,TimeUnit.MINUTES)){ p.destroyForcibly(); throw new IllegalStateException("Transcription timed out"); }
      String json=Files.readString(out).trim();
      if(json.isEmpty()) throw new IllegalStateException("Python failed: "+Files.readString(err));
      JsonNode n=new ObjectMapper().readTree(json);
      if(n.has("error")) throw new IllegalStateException(n.get("error").asText());
      return new Result(n.get("text").asText(),n.get("duration").asDouble());
    } finally { Files.deleteIfExists(out); Files.deleteIfExists(err); }
  }
}
