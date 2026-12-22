package com.stt.service;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Path;
public interface AudioStorage { Path save(MultipartFile file) throws Exception; }
