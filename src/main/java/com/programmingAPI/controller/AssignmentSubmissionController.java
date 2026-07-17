package com.programmingAPI.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.programmingAPI.entity.Assignment;
import com.programmingAPI.entity.AssignmentSubmission;
import com.programmingAPI.entity.Student;
import com.programmingAPI.service.AssignmentService;
import com.programmingAPI.service.AssignmentSubmissionService;
import com.programmingAPI.service.StudentService;

@Controller
public class AssignmentSubmissionController {

    @Autowired
    private AssignmentSubmissionService submissionService;

    @Autowired
    private AssignmentService assignmentService;

    @Autowired
    private StudentService studentService;

    private static final String UPLOAD_DIR = "uploads/";
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

    // Helper to get current student
    private Student getCurrentStudent(Authentication authentication) {
        if (authentication == null) return null;
        return studentService.getStudentByEmail(authentication.getName()).orElse(null);
    }

    @GetMapping("/student/assignments/{id}/submit")
    public String showSubmitPage(@PathVariable Long id, Authentication authentication, Model model) {
        Student student = getCurrentStudent(authentication);
        if (student == null) return "redirect:/login";

        Assignment assignment = assignmentService.getAssignmentById(id);
        if (assignment == null) return "redirect:/myAssignment";

        if (!assignment.getStudent().getId().equals(student.getId())) {
            return "redirect:/myAssignment"; // Can only submit own assignment
        }

        Optional<AssignmentSubmission> existingSub = submissionService.getSubmissionByAssignmentAndStudent(id, student.getId());
        
        model.addAttribute("assignment", assignment);
        model.addAttribute("existingSubmission", existingSub.orElse(null));

        return "student-submit-assignment";
    }

    @PostMapping("/student/assignments/{id}/submit")
    public String submitAssignment(@PathVariable Long id, 
                                   @RequestParam("file") MultipartFile file,
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        Student student = getCurrentStudent(authentication);
        if (student == null) return "redirect:/login";

        Assignment assignment = assignmentService.getAssignmentById(id);
        if (assignment == null) return "redirect:/myAssignment";

        // Check if already submitted
        if (submissionService.getSubmissionByAssignmentAndStudent(id, student.getId()).isPresent()) {
            redirectAttributes.addFlashAttribute("error", "You have already submitted this assignment.");
            return "redirect:/student/assignments/" + id + "/submit";
        }

        // Validate file size
        if (file.getSize() > MAX_FILE_SIZE) {
            redirectAttributes.addFlashAttribute("error", "File size exceeds the 5MB limit.");
            return "redirect:/student/assignments/" + id + "/submit";
        }

        // Validate file type
        String fileName = org.springframework.util.StringUtils.cleanPath(file.getOriginalFilename());
        if (fileName == null || !(fileName.toLowerCase().endsWith(".pdf") || 
                                  fileName.toLowerCase().endsWith(".doc") || 
                                  fileName.toLowerCase().endsWith(".docx") || 
                                  fileName.toLowerCase().endsWith(".zip"))) {
            redirectAttributes.addFlashAttribute("error", "Invalid file type. Only PDF, DOC, DOCX, and ZIP are allowed.");
            return "redirect:/student/assignments/" + id + "/submit";
        }

        try {
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // Remove any potential directory paths from the client's file name
            if (fileName.contains("..")) {
                throw new SecurityException("Cannot store file with relative path outside current directory");
            }

            String newFileName = student.getId() + "_" + assignment.getId() + "_" + System.currentTimeMillis() + "_" + fileName;
            Path path = Paths.get(UPLOAD_DIR + newFileName);
            Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

            AssignmentSubmission submission = new AssignmentSubmission();
            submission.setAssignment(assignment);
            submission.setStudent(student);
            submission.setFileName(fileName);
            submission.setFilePath(path.toString());
            submission.setSubmissionDate(LocalDateTime.now());

            submissionService.saveSubmission(submission);
            redirectAttributes.addFlashAttribute("success", "Assignment submitted successfully!");

        } catch (IOException e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "An error occurred while uploading the file.");
        }

        return "redirect:/student/assignments/" + id + "/submit";
    }

    @GetMapping("/admin/assignments/submissions")
    public String viewAllSubmissions(Model model) {
        List<AssignmentSubmission> submissions = submissionService.getAllSubmissions();
        model.addAttribute("submissions", submissions);
        return "admin-submissions";
    }

    @GetMapping("/admin/assignments/submissions/{id}/download")
    public ResponseEntity<Resource> downloadSubmission(@PathVariable Long id) {
        Optional<AssignmentSubmission> submissionOpt = submissionService.getSubmissionById(id);
        if (!submissionOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        AssignmentSubmission submission = submissionOpt.get();
        File file = new File(submission.getFilePath());

        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        try {
            Path path = Paths.get(file.getAbsolutePath());
            ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(path));

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + submission.getFileName() + "\"")
                    .contentLength(file.length())
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/admin/assignments/submissions/{id}/delete")
    public String deleteSubmission(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<AssignmentSubmission> submissionOpt = submissionService.getSubmissionById(id);
        if (submissionOpt.isPresent()) {
            AssignmentSubmission submission = submissionOpt.get();
            File file = new File(submission.getFilePath());
            if (file.exists()) {
                file.delete();
            }
            submissionService.deleteSubmission(id);
            redirectAttributes.addFlashAttribute("success", "Submission deleted successfully.");
        }
        return "redirect:/admin/assignments/submissions";
    }
}
