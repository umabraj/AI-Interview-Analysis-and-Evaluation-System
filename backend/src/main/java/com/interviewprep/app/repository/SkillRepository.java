package com.interviewprep.app.repository;

import com.interviewprep.app.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    List<Skill> findByResumeUserId(Long userId);
}
