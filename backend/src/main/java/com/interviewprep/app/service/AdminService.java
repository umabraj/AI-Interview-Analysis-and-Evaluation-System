package com.interviewprep.app.service;

import com.interviewprep.app.dto.AppDtos.UserAdminDto;
import com.interviewprep.app.repository.InterviewRepository;
import com.interviewprep.app.repository.InterviewResultRepository;
import com.interviewprep.app.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AdminService {
    private final UserRepository userRepository;
    private final InterviewRepository interviewRepository;
    private final InterviewResultRepository resultRepository;

    public AdminService(UserRepository userRepository, InterviewRepository interviewRepository,
                        InterviewResultRepository resultRepository) {
        this.userRepository = userRepository;
        this.interviewRepository = interviewRepository;
        this.resultRepository = resultRepository;
    }

    public List<UserAdminDto> users() {
        return userRepository.findAll().stream()
                .map(u -> new UserAdminDto(
                        u.id,
                        u.name,
                        u.email,
                        u.role.name(),
                        u.createdAt,
                        interviewRepository.countByUserId(u.id),
                        resultRepository.countByInterviewUserId(u.id)
                ))
                .toList();
    }

    public Map<String, Object> overview() {
        int average = (int) resultRepository.findAll().stream().mapToInt(r -> r.averageScore).average().orElse(0);
        return Map.of(
                "totalUsers", userRepository.count(),
                "totalInterviews", interviewRepository.count(),
                "attendedInterviews", resultRepository.count(),
                "averageScore", average,
                "reportsGenerated", resultRepository.count()
        );
    }
}
