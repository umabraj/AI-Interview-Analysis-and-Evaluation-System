package com.interviewprep.app.service;

import com.interviewprep.app.dto.AppDtos.*;
import com.interviewprep.app.entity.Interview;
import com.interviewprep.app.entity.InterviewResult;
import com.interviewprep.app.entity.QuestionType;
import com.interviewprep.app.entity.Recommendation;
import com.interviewprep.app.repository.InterviewRepository;
import com.interviewprep.app.repository.InterviewResultRepository;
import com.interviewprep.app.repository.RecommendationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {
    private final InterviewRepository interviewRepository;
    private final InterviewResultRepository resultRepository;
    private final RecommendationRepository recommendationRepository;

    public AnalyticsService(InterviewRepository interviewRepository, InterviewResultRepository resultRepository,
                            RecommendationRepository recommendationRepository) {
        this.interviewRepository = interviewRepository;
        this.resultRepository = resultRepository;
        this.recommendationRepository = recommendationRepository;
    }

    @Transactional(readOnly = true)
    public AnalyticsDto analytics(Long userId) {
        List<InterviewResult> results = new ArrayList<>(resultRepository.findByInterviewUserId(userId));
        results.sort(Comparator
                .comparing((InterviewResult r) -> Optional.ofNullable(r.createdAt).orElse(Instant.EPOCH))
                .thenComparing(r -> Optional.ofNullable(r.id).orElse(0L)));
        int average = (int) results.stream().mapToInt(r -> r.averageScore).average().orElse(0);
        List<Interview> interviews = interviewRepository.findByUserIdOrderByStartedAtDesc(userId);
        long totalInterviews = interviews.size();
        long attendedInterviews = results.size();
        long pendingInterviews = Math.max(0, totalInterviews - attendedInterviews);
        Map<String, Integer> performance = skillPerformance(results, interviews);
        List<Integer> progress = results.stream().map(r -> r.averageScore).toList();
        List<RecommendationDto> recommendations = recommendationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toDto).toList();
        return new AnalyticsDto(
                totalInterviews,
                attendedInterviews,
                pendingInterviews,
                average,
                topAreas(results, true),
                topAreas(results, false),
                performance,
                progress,
                recommendations
        );
    }

    private Map<String, Integer> skillPerformance(List<InterviewResult> results, List<Interview> interviews) {
        Map<String, Integer> performance = new LinkedHashMap<>();
        performance.put("Technical", questionTypeAverage(interviews, QuestionType.TECHNICAL, QuestionType.CODING));
        performance.put("Aptitude", questionTypeAverage(interviews, QuestionType.APTITUDE));
        performance.put("Communication", (int) results.stream().mapToInt(r -> r.communicationScore).average().orElse(0));
        performance.put("Relevance", (int) results.stream().mapToInt(r -> r.relevanceScore).average().orElse(0));
        return performance;
    }

    private int questionTypeAverage(List<Interview> interviews, QuestionType... types) {
        Set<QuestionType> allowed = Set.of(types);
        return (int) interviews.stream()
                .filter(interview -> interview.questions != null)
                .flatMap(interview -> interview.questions.stream())
                .filter(q -> allowed.contains(q.type))
                .map(q -> q.score)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);
    }
    private int aptitudeAverage(List<Interview> interviews) {
        return (int) interviews.stream()
                .filter(interview -> interview.questions != null)
                .flatMap(interview -> interview.questions.stream())
                .filter(q -> q.type == QuestionType.APTITUDE)
                .map(q -> q.score)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);
    }

    private List<String> topAreas(List<InterviewResult> results, boolean strong) {
        Map<String, Long> counts = results.stream()
                .map(result -> strong ? result.strongAreas : result.weakAreas)
                .filter(Objects::nonNull)
                .flatMap(value -> Arrays.stream(value.split(",")))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.groupingBy(s -> s, Collectors.counting()));

        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .limit(4)
                .toList();
    }

    private RecommendationDto toDto(Recommendation recommendation) {
        return new RecommendationDto(recommendation.id, recommendation.topic, recommendation.message, recommendation.priority, recommendation.createdAt);
    }
}
