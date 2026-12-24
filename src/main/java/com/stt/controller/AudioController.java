package com.stt.controller;
import com.stt.entity.Transcript;
import com.stt.service.AudioProcessingService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
@RestController
public class AudioController {
  private final AudioProcessingService service;
  public AudioController(AudioProcessingService s){service=s;}
  @PostMapping("/api/audio/upload")
  public Transcript upload(@RequestParam("file") MultipartFile file,@SessionAttribute("uid") Long uid) throws Exception { return service.process(file,uid); }
}
