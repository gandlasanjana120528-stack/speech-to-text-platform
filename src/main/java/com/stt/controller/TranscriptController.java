package com.stt.controller;
import com.stt.service.TranscriptService;
import com.stt.search.TranscriptSearchService;
import org.springframework.web.bind.annotation.*;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import java.nio.charset.StandardCharsets;
@RestController @RequestMapping("/api")
public class TranscriptController {
  private final TranscriptService service; private final TranscriptSearchService search;
  public TranscriptController(TranscriptService s,TranscriptSearchService q){service=s;search=q;}
  @GetMapping("/transcripts") public Object all(@SessionAttribute("uid") Long uid){return service.all(uid);}
  @GetMapping("/transcripts/{id}") public Object one(@PathVariable Long id,@SessionAttribute("uid") Long uid){return service.get(id,uid);}
  @GetMapping("/search") public Object search(@RequestParam String q,@SessionAttribute("uid") Long uid) throws Exception {return search.search(q,uid);}
  @GetMapping("/dashboard/stats") public Object stats(@SessionAttribute("uid") Long uid){return service.stats(uid);}
  @GetMapping("/transcripts/{id}/download")
  public ResponseEntity<byte[]> text(@PathVariable Long id,@SessionAttribute("uid") Long uid){
    var t=service.get(id,uid);
    if(t.transcriptText==null) throw new java.util.NoSuchElementException("No transcript to download");
    return ResponseEntity.ok().header("Content-Disposition",attachment(t.fileName+".txt"))
        .header("Content-Type","text/plain;charset=UTF-8").body(t.transcriptText.getBytes(StandardCharsets.UTF_8));
  }
  @GetMapping("/transcripts/{id}/audio")
  public ResponseEntity<FileSystemResource> audio(@PathVariable Long id,@SessionAttribute("uid") Long uid){
    var t=service.get(id,uid);
    var file=new FileSystemResource(t.audioFilePath);
    if(!file.exists()) throw new java.util.NoSuchElementException("Audio file not found");
    return ResponseEntity.ok().header("Content-Disposition",attachment(t.fileName))
        .header("Content-Type","application/octet-stream").body(file);
  }
  private String attachment(String name){
    return ContentDisposition.attachment().filename(name,StandardCharsets.UTF_8).build().toString();
  }
}
