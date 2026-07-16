package com.programmingAPI.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.programmingAPI.entity.Admin;
import com.programmingAPI.entity.User;
import com.programmingAPI.service.AdminService;
import com.programmingAPI.service.UserService;
import com.programmingAPI.service.ActivityLogService;

import java.util.Optional;

@Controller
@RequestMapping("/admin/profile")
public class AdminProfileController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserService userService;

    @Autowired
    private ActivityLogService activityLogService;

    @GetMapping
    public String viewProfile(Authentication authentication, Model model) {
        if (authentication == null) {
            return "redirect:/login";
        }
        String username = authentication.getName();
        Admin admin = adminService.getAdminByUsername(username);

        if (admin == null) {
            // Lazy-create profile if missing
            admin = new Admin();
            admin.setUsername(username);
            admin.setEmail(username);
            admin.setName("Administrator");
            admin.setPassword("admin123");
            adminService.saveAdmin(admin);
        }

        model.addAttribute("admin", admin);
        return "admin-profile";
    }

    @PostMapping("/save")
    public String saveProfile(@ModelAttribute Admin admin, Authentication authentication, Model model) {
        if (authentication == null) {
            return "redirect:/login";
        }
        String username = authentication.getName();
        Admin existingAdmin = adminService.getAdminByUsername(username);

        if (existingAdmin == null) {
            return "redirect:/login";
        }

        // Validate password
        if (admin.getPassword() == null || admin.getPassword().length() < 6) {
            model.addAttribute("error", "Password must be at least 6 characters.");
            model.addAttribute("admin", admin);
            return "admin-profile";
        }

        // Check if password changed
        boolean pwdChanged = !existingAdmin.getPassword().equals(admin.getPassword());

        // Update fields
        existingAdmin.setName(admin.getName());
        existingAdmin.setEmail(admin.getEmail());
        existingAdmin.setPhone(admin.getPhone());
        existingAdmin.setDesignation(admin.getDesignation());
        existingAdmin.setDepartment(admin.getDepartment());
        existingAdmin.setAbout(admin.getAbout());
        existingAdmin.setPassword(admin.getPassword());
        if (admin.getProfilePicture() != null && !admin.getProfilePicture().isEmpty()) {
            existingAdmin.setProfilePicture(admin.getProfilePicture());
        }

        adminService.saveAdmin(existingAdmin);

        // Update credentials in User repository
        Optional<User> userOpt = userService.getUserByEmail(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setName(admin.getName());
            user.setPassword(admin.getPassword());
            userService.saveUser(user);
        }

        activityLogService.logActivity(username, "Admin Profile Updated");
        if (pwdChanged) {
            activityLogService.logActivity(username, "Admin Password Updated");
        }

        model.addAttribute("success", true);
        model.addAttribute("admin", existingAdmin);
        return "admin-profile";
    }
}
