package com.stt.repository;
import com.stt.entity.Transcript;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TranscriptRepository extends JpaRepository<Transcript,Long> {
  List<Transcript> findByOwnerIdOrderByUploadDateDesc(Long ownerId);
  List<Transcript> findByTranscriptionStatus(String status);
}
