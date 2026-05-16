package com.interviewprep.app.controller;

import com.interviewprep.app.dto.AppDtos.*;
import com.interviewprep.app.security.UserPrincipal;
import com.interviewprep.app.service.InterviewService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {
    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @PostMapping("/generate")
    public InterviewDto generate(@AuthenticationPrincipal UserPrincipal principal, @RequestBody GenerateQuestionsRequest request) {
        return interviewService.start(principal.getId(), request);
    }

    @GetMapping
    public List<InterviewDto> list(@AuthenticationPrincipal UserPrincipal principal) {
        return interviewService.list(principal.getId());
    }

    @PostMapping("/{interviewId}/submit")
    public ResultDto submit(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long interviewId, @RequestBody AnswerRequest request) {
        return interviewService.submit(principal.getId(), interviewId, request);
    }

    @GetMapping("/{interviewId}/result")
    public ResultDto result(@AuthenticationPrincipal UserPrincipal principal, @PathVariable Long interviewId) {
        return interviewService.result(principal.getId(), interviewId);
    }
}
