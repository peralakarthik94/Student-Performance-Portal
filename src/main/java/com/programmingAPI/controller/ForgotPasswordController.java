package com.programmingAPI.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.programmingAPI.service.ForgotPasswordService;
import com.programmingAPI.service.ActivityLogService;
import com.programmingAPI.service.EmailService;

@Controller
public class ForgotPasswordController {

    @Autowired
    private ForgotPasswordService forgotPasswordService;

    @Autowired
    private ActivityLogService activityLogService;

    @Autowired
    private EmailService emailService;

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password/verify")
    public String verifyEmail(@RequestParam("email") String email, Model model) {
        if (forgotPasswordService.emailExists(email)) {
            model.addAttribute("email", email);
            return "reset-password";
        } else {
            return "redirect:/forgot-password?error";
        }
    }

    @PostMapping("/forgot-password/reset")
    public String resetPassword(@RequestParam("email") String email,
                                @RequestParam("password") String password,
                                @RequestParam("confirmPassword") String confirmPassword) {
        
        if (password == null || password.isEmpty()) {
            return "redirect:/forgot-password?emptyPassword&email=" + email;
        }

        if (!password.equals(confirmPassword)) {
            return "redirect:/forgot-password?mismatch&email=" + email;
        }

        if (password.length() < 6) {
            return "redirect:/forgot-password?invalidLength&email=" + email;
        }

        forgotPasswordService.updatePassword(email, password);

        // Track audit logs and send warning mail
        activityLogService.logActivity(email, "Password Reset via Forgot Password Portal");
        emailService.sendPasswordChangeEmail(email, email);

        return "redirect:/login?resetSuccess";
    }
}
