package com.interviewprep.app.controller;

import com.interviewprep.app.dto.AppDtos.AnalyticsDto;
import com.interviewprep.app.security.UserPrincipal;
import com.interviewprep.app.service.AnalyticsService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping
    public AnalyticsDto analytics(@AuthenticationPrincipal UserPrincipal principal) {
        return analyticsService.analytics(principal.getId());
    }
}
