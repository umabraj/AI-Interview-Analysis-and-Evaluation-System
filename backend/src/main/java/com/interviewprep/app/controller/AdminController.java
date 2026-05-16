package com.interviewprep.app.controller;

import com.interviewprep.app.dto.AppDtos.UserAdminDto;
import com.interviewprep.app.service.AdminService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/overview")
    public Map<String, Object> overview() {
        return adminService.overview();
    }

    @GetMapping("/users")
    public List<UserAdminDto> users() {
        return adminService.users();
    }
}
