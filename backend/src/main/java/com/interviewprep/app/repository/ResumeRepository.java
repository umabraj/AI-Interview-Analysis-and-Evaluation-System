package com.interviewprep.app.repository;

import com.interviewprep.app.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    List<Resume> findByUserIdOrderByUploadedAtDesc(Long userId);
    Optional<Resume> findFirstByUserIdOrderByUploadedAtDesc(Long userId);
}
