package com.stt.service;
import com.stt.entity.Transcript;
import com.stt.repository.TranscriptRepository;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class TranscriptService {
  private final TranscriptRepository repo;
  public TranscriptService(TranscriptRepository repo){this.repo=repo;}
  public Transcript save(Transcript t){return repo.save(t);}
  public List<Transcript> all(Long owner){return repo.findByOwnerIdOrderByUploadDateDesc(owner);}
  public Transcript get(Long id,Long owner){return repo.findById(id).filter(t->owner.equals(t.ownerId)).orElseThrow(()->new NoSuchElementException("Transcript not found"));}
  public Map<String,Object> stats(Long owner){
    List<Transcript> all=all(owner);
    return Map.of("recordings",all.size(),
      "transcripts",all.stream().filter(t->"COMPLETED".equals(t.transcriptionStatus)).count(),
      "recent",all.stream().limit(5).toList());
  }
}
