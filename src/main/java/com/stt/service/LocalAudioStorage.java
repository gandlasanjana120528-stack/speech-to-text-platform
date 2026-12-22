package com.stt.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;
import java.util.UUID;
@Service
public class LocalAudioStorage implements AudioStorage {
  @Value("${app.upload-dir}") String dir;
  public Path save(MultipartFile f) throws Exception {
    String name=f.getOriginalFilename();
    if(f.isEmpty()||name==null||!name.toLowerCase().matches(".*\\.(mp3|wav|m4a|flac|ogg)"))
      throw new IllegalArgumentException("Choose a non-empty MP3, WAV, M4A, FLAC or OGG file");
    Path folder=Files.createDirectories(Path.of(dir).toAbsolutePath());
    // Random name prevents overwriting and unsafe paths
    Path target=folder.resolve(UUID.randomUUID()+name.substring(name.lastIndexOf('.')).toLowerCase());
    f.transferTo(target);
    return target;
  }
}
