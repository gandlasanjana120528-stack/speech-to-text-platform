package com.stt.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
public class Transcript {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  public String fileName;
  @JsonIgnore public Long ownerId;
  @JsonIgnore public String audioFilePath;
  @Column(length=1000000) public String transcriptText;
  public LocalDateTime uploadDate;
  public String transcriptionStatus; // PROCESSING, COMPLETED, FAILED
  public Double duration;
  @Column(length=2000) public String errorMessage;
}
