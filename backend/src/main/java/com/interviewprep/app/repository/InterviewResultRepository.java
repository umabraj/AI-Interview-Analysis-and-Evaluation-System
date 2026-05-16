package com.interviewprep.app.repository;

import com.interviewprep.app.entity.InterviewResult;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterviewResultRepository extends JpaRepository<InterviewResult, Long> {
    @EntityGraph(attributePaths = {"interview", "interview.questions"})
    Optional<InterviewResult> findByInterviewId(Long interviewId);
    List<InterviewResult> findByInterviewUserId(Long userId);
    long countByInterviewUserId(Long userId);
}
