package com.programmingAPI.advice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.programmingAPI.entity.Student;
import com.programmingAPI.entity.Admin;
import com.programmingAPI.service.StudentService;
import com.programmingAPI.repository.AdminRepository;

@ControllerAdvice
public class GlobalModelAdvice {

    @Autowired
    private StudentService studentService;

    @Autowired
    private AdminRepository adminRepository;

    @ModelAttribute
    public void addAttributes(Model model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            if (isAdmin) {
                Admin admin = adminRepository.findByUsername(username);
                if (admin != null) {
                    model.addAttribute("currentAdminName", admin.getName());
                    model.addAttribute("currentAdminPhoto", admin.getProfilePicture());
                    model.addAttribute("currentAdminDesignation", admin.getDesignation());
                }
            } else {
                studentService.getStudentByEmail(username).ifPresent(student -> {
                    model.addAttribute("currentStudentName", student.getName());
                    model.addAttribute("currentStudentPhoto", student.getProfilePhoto());
                    model.addAttribute("currentStudentDept", student.getDepartment());
                });
            }
        }
    }
}
