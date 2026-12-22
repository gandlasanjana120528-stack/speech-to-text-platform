package com.stt.speech;
import java.nio.file.Path;
/** Swap the implementation later (for example, a cloud service). */
public interface SpeechRecognizer {
  Result transcribe(Path audio) throws Exception;
  record Result(String text,Double duration){}
}
