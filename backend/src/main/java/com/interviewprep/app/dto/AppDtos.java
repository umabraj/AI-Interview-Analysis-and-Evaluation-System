package com.interviewprep.app.dto;

import com.interviewprep.app.entity.Difficulty;
import com.interviewprep.app.entity.QuestionType;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public class AppDtos {
    public record SkillDto(Long id, String name, String category) {}
    public record ResumeDto(Long id, String fileName, List<SkillDto> skills, String education, Instant uploadedAt, String suggestedDomain, String suggestedDomainReason) {}
    public record GenerateQuestionsRequest(String roleName, Difficulty difficulty, int count) {}
    public record QuestionDto(Long id, QuestionType type, String prompt, String expectedKeywords, String answer, Integer score, String feedback) {}
    public record InterviewDto(Long id, String roleName, Difficulty difficulty, Instant startedAt, Instant completedAt, List<QuestionDto> questions) {}
    public record AnswerRequest(Map<Long, String> answers) {}
    public record QuestionResultDto(Long id, String prompt, QuestionType type, String answer, Integer score, String feedback, String explanation, String correctAnswer, String correctExplanation) {}
    public record ResultDto(Long interviewId, int averageScore, int technicalScore, int communicationScore, int relevanceScore, String strongAreas, String weakAreas, String summaryFeedback, List<QuestionResultDto> questions) {}
    public record RecommendationDto(Long id, String topic, String message, String priority, Instant createdAt) {}
    public record AnalyticsDto(long totalInterviews, long attendedInterviews, long pendingInterviews, int averageScore, List<String> strongAreas, List<String> weakAreas, Map<String, Integer> skillPerformance, List<Integer> progress, List<RecommendationDto> recommendations) {}
    public record UserAdminDto(Long id, String name, String email, String role, Instant createdAt, long totalInterviews, long attendedInterviews) {}
    public record ChatRequest(String message) {}
    public record ChatResponse(String reply) {}
}
