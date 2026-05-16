package com.interviewprep.app.controller;

import com.interviewprep.app.dto.AppDtos.ResumeDto;
import com.interviewprep.app.security.UserPrincipal;
import com.interviewprep.app.service.ResumeService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {
    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping
    public ResumeDto upload(@AuthenticationPrincipal UserPrincipal principal, @RequestParam("file") MultipartFile file) throws IOException {
        return resumeService.upload(principal.getId(), file);
    }

    @GetMapping
    public List<ResumeDto> list(@AuthenticationPrincipal UserPrincipal principal) {
        return resumeService.list(principal.getId());
    }
}
