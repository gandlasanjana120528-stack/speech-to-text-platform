package com.stt.controller;
import com.stt.service.TranscriptService;
import com.stt.search.TranscriptSearchService;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api")
public class TranscriptController {
  private final TranscriptService service; private final TranscriptSearchService search;
  public TranscriptController(TranscriptService s,TranscriptSearchService q){service=s;search=q;}
  @GetMapping("/transcripts") public Object all(){return service.all();}
  @GetMapping("/transcripts/{id}") public Object one(@PathVariable Long id){return service.get(id);}
  @GetMapping("/search") public Object search(@RequestParam String q) throws Exception {return search.search(q);}
  @GetMapping("/dashboard/stats") public Object stats(){return service.stats();}
}
