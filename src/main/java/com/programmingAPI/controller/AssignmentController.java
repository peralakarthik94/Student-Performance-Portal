package com.programmingAPI.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.programmingAPI.entity.Assignment;
import com.programmingAPI.entity.Student;
import com.programmingAPI.service.AssignmentService;
import com.programmingAPI.service.StudentService;

@Controller
public class AssignmentController {

    @Autowired
    private AssignmentService assignmentService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private com.programmingAPI.service.NotificationService notificationService;

    @Autowired
    private com.programmingAPI.service.ActivityLogService activityLogService;

    @Autowired
    private com.programmingAPI.service.EmailService emailService;

    @GetMapping("/assignment")
    public String viewAssignments(Model model) {

        List<Assignment> list = assignmentService.getAllAssignments();

        model.addAttribute("assignment", list);

        return "assignment";
    }

    @GetMapping("/addAssignment")
    public String addAssignment(Model model) {

        model.addAttribute("assignment", new Assignment());

        model.addAttribute("students", studentService.getAllStudents());

        return "add-assignment";
    }

    @PostMapping("/saveAssignment")
    public String saveAssignment(@ModelAttribute Assignment assignment,
                                 @RequestParam Long studentId,
                                 org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {

        Student student = studentService.getStudentById(studentId).get();

        assignment.setStudent(student);

        double percentage =
                ((double) assignment.getMarksObtained()
                        / assignment.getMaxMarks()) * 100;

        assignment.setPercentage(percentage);

        assignmentService.saveAssignment(assignment);
        if (assignment.getStudent() != null) {
            notificationService.addNotification("Assignment Added: " + assignment.getTitle() + " - " + assignment.getMarksObtained() + "/" + assignment.getMaxMarks() + " (" + String.format("%.1f", assignment.getPercentage()) + "%)", assignment.getStudent());
            activityLogService.logActivity("ADMIN", "Assignment Added: Student " + assignment.getStudent().getName() + ", Assignment: " + assignment.getTitle());
            boolean emailSent = emailService.sendAssignmentAlertEmail(assignment.getStudent().getEmail(), assignment.getStudent().getName(), assignment.getTitle(), assignment.getMaxMarks());
            if (emailSent) {
                redirectAttributes.addFlashAttribute("success_email", "Email notification sent successfully.");
            } else {
                redirectAttributes.addFlashAttribute("error_email", "Failed to send email notification.");
            }
        }

        return "redirect:/assignment";
    }

    @GetMapping("/deleteAssignment/{id}")
    public String deleteAssignment(@PathVariable Long id) {

        assignmentService.deleteAssignment(id);

        return "redirect:/assignment";
    }

    @Autowired
    private com.programmingAPI.service.AssignmentSubmissionService assignmentSubmissionService;

    @GetMapping("/myAssignment")
    public String myAssignment(Authentication authentication, Model model) {

        String email = authentication.getName();

        Student student = studentService.getStudentByEmail(email).orElse(null);

        if(student == null){
            return "redirect:/login";
        }

        model.addAttribute(
                "myAssignments",
                assignmentService.getStudentAssignments(student.getId())
        );

        List<com.programmingAPI.entity.AssignmentSubmission> submissions = assignmentSubmissionService.getSubmissionsByStudent(student.getId());
        java.util.Set<Long> submittedAssignmentIds = submissions.stream().map(s -> s.getAssignment().getId()).collect(java.util.stream.Collectors.toSet());
        model.addAttribute("submittedAssignmentIds", submittedAssignmentIds);

        return "my-assignment";
    }
}