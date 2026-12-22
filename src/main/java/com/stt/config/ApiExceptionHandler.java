package com.stt.config;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler(IllegalArgumentException.class) ResponseEntity<?> bad(Exception e){return reply(400,e.getMessage());}
  @ExceptionHandler(NoSuchElementException.class) ResponseEntity<?> missing(Exception e){return reply(404,e.getMessage());}
  @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class) ResponseEntity<?> big(Exception e){return reply(413,"File is larger than 100 MB");}
  private ResponseEntity<?> reply(int code,String m){return ResponseEntity.status(code).body(java.util.Map.of("message",m));}
}
