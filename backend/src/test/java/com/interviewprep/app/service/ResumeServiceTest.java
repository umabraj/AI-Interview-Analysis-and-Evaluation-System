package com.interviewprep.app.service;

import com.interviewprep.app.repository.ResumeRepository;
import com.interviewprep.app.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class ResumeServiceTest {

    private final ResumeService resumeService = new ResumeService(
            mock(ResumeRepository.class),
            mock(UserRepository.class)
    );

    @Test
    void extractsOnlyExplicitWholeTermSkills() {
        Set<String> skills = ReflectionTestUtils.invokeMethod(
                resumeService,
                "extractSkills",
                """
                Uma B
                Email: uma@gmail.com
                Skills: JavaScript, React, MySQL
                """
        );

        assertThat(skills).contains("JavaScript", "React", "MySQL");
        assertThat(skills).doesNotContain("AI", "Java", "SQL");
    }

    @Test
    void extractsSkillsMentionedInSkillsSectionWithoutDefaultFallback() {
        Set<String> skills = ReflectionTestUtils.invokeMethod(
                resumeService,
                "extractSkills",
                """
                Profile
                Fresher seeking opportunities.

                Technical Skills
                Figma, Excel, Tableau

                Education
                Bachelor of Technology
                """
        );

        assertThat(skills).containsExactlyInAnyOrder("Figma", "Excel", "Tableau");
    }

    @Test
    void returnsEmptyWhenNoSkillsAreMentioned() {
        Set<String> skills = ReflectionTestUtils.invokeMethod(
                resumeService,
                "extractSkills",
                """
                Profile
                Fresher seeking opportunities.
                Education
                Bachelor of Technology
                """
        );

        assertThat(skills).isEmpty();
    }
}
