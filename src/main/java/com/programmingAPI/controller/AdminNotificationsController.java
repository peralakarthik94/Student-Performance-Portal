package com.programmingAPI.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.programmingAPI.entity.Notification;
import com.programmingAPI.entity.Student;
import com.programmingAPI.service.NotificationService;
import com.programmingAPI.service.StudentService;
import com.programmingAPI.service.ActivityLogService;

import java.util.List;
import java.util.ArrayList;

@Controller
@RequestMapping("/admin/notifications")
public class AdminNotificationsController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private ActivityLogService activityLogService;

    @Autowired
    private com.programmingAPI.service.EmailService emailService;

    @GetMapping
    public String viewNotifications(Model model) {
        model.addAttribute("notifications", notificationService.getAllNotifications());
        return "admin-notifications";
    }

    @GetMapping("/add")
    public String addNotificationPage(Model model) {
        model.addAttribute("notification", new Notification());
        model.addAttribute("students", studentService.getAllStudents());
        
        // Extract unique department values
        List<String> departments = studentService.getAllStudents().stream()
                .map(Student::getDepartment)
                .distinct()
                .collect(java.util.stream.Collectors.toList());
        model.addAttribute("departments", departments);

        return "add-notification";
    }

    @PostMapping("/save")
    public String saveNotification(@ModelAttribute Notification notification,
                                   @RequestParam(value = "targetStudentEmail", required = false) String targetStudentEmail,
                                   @RequestParam(value = "targetDepartment", required = false) String targetDepartment,
                                   @RequestParam("visibilityType") String visibilityType,
                                   org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        
        Student student = null;
        if ("STUDENT".equalsIgnoreCase(visibilityType) && targetStudentEmail != null && !targetStudentEmail.isEmpty()) {
            notification.setVisibleTo(targetStudentEmail);
            student = studentService.getStudentByEmail(targetStudentEmail).orElse(null);
        } else if ("DEPARTMENT".equalsIgnoreCase(visibilityType) && targetDepartment != null && !targetDepartment.isEmpty()) {
            notification.setVisibleTo(targetDepartment);
        } else {
            notification.setVisibleTo("ALL");
        }

        notification.setStudent(student);
        notificationService.addNotification(notification.getTitle(), notification.getMessage(), notification.getVisibleTo(), student);

        activityLogService.logActivity("ADMIN", "Created Notification: " + notification.getTitle() + " (Target: " + notification.getVisibleTo() + ")");

        boolean allEmailsSent = true;
        if ("STUDENT".equalsIgnoreCase(visibilityType) && student != null) {
            allEmailsSent = emailService.sendNotificationAlertEmail(student.getEmail(), student.getName(), notification.getTitle(), notification.getMessage());
        } else if ("DEPARTMENT".equalsIgnoreCase(visibilityType) && targetDepartment != null) {
            for (Student s : studentService.getAllStudents()) {
                if (targetDepartment.equalsIgnoreCase(s.getDepartment())) {
                    boolean sent = emailService.sendNotificationAlertEmail(s.getEmail(), s.getName(), notification.getTitle(), notification.getMessage());
                    if (!sent) allEmailsSent = false;
                }
            }
        } else {
            for (Student s : studentService.getAllStudents()) {
                boolean sent = emailService.sendNotificationAlertEmail(s.getEmail(), s.getName(), notification.getTitle(), notification.getMessage());
                if (!sent) allEmailsSent = false;
            }
        }

        if (allEmailsSent) {
            redirectAttributes.addFlashAttribute("success_email", "Notification published and emails sent successfully.");
        } else {
            redirectAttributes.addFlashAttribute("error_email", "Notification published, but failed to send some emails.");
        }

        return "redirect:/admin/notifications";
    }

    @GetMapping("/delete/{id}")
    public String deleteNotification(@PathVariable Long id) {
        Notification notification = notificationService.getNotificationById(id);
        notificationService.deleteNotification(id);
        if (notification != null) {
            activityLogService.logActivity("ADMIN", "Deleted Notification: " + notification.getTitle());
        }
        return "redirect:/admin/notifications";
    }
}
