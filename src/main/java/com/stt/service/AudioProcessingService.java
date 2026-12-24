package com.stt.service;
import com.stt.entity.Transcript;
import com.stt.search.LuceneIndexService;
import com.stt.speech.SpeechRecognizer;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Path;
import java.time.LocalDateTime;
@Service
public class AudioProcessingService {
  private final AudioStorage storage; private final SpeechRecognizer speech;
  private final TranscriptService transcripts; private final LuceneIndexService index;
  public AudioProcessingService(AudioStorage a,SpeechRecognizer s,TranscriptService t,LuceneIndexService i){storage=a;speech=s;transcripts=t;index=i;}
  public Transcript process(MultipartFile file,Long owner) throws Exception {
    Path path=storage.save(file);
    Transcript t=new Transcript();
    t.ownerId=owner; t.fileName=file.getOriginalFilename(); t.audioFilePath=path.toString();
    t.uploadDate=LocalDateTime.now(); t.transcriptionStatus="PROCESSING";
    t=transcripts.save(t);
    try {
      var r=speech.transcribe(path);
      t.transcriptText=r.text(); t.duration=r.duration(); t.transcriptionStatus="COMPLETED";
    } catch(Exception e){
      String m=String.valueOf(e.getMessage());
      t.transcriptionStatus="FAILED"; t.errorMessage=m.substring(Math.max(0,m.length()-1900));
    }
    t=transcripts.save(t);
    // If indexing fails, the H2 row is safe and is re-indexed at next startup
    if("COMPLETED".equals(t.transcriptionStatus)) index.index(t);
    return t;
  }
}
