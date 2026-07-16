package com.programmingAPI.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.programmingAPI.service.ActivityLogService;

@Controller
@RequestMapping("/admin/logs")
public class AdminLogsController {

    @Autowired
    private ActivityLogService activityLogService;

    @GetMapping
    public String viewLogs(Model model) {
        model.addAttribute("logs", activityLogService.getAllLogs());
        return "admin-logs";
    }
}
