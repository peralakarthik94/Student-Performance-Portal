package com.programmingAPI.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.programmingAPI.entity.Prediction;
import com.programmingAPI.entity.Student;
import com.programmingAPI.service.PredictionService;
import com.programmingAPI.service.StudentService;

@Controller
public class PredictionController {

    @Autowired
    private PredictionService predictionService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private com.programmingAPI.service.NotificationService notificationService;

    @Autowired
    private com.programmingAPI.service.ActivityLogService activityLogService;

    @Autowired
    private com.programmingAPI.service.EmailService emailService;

    // Admin - View all predictions
    @GetMapping("/prediction")
    public String viewPrediction(Model model) {

        model.addAttribute(
                "prediction",
                predictionService.getAllPredictions());

        return "prediction";
    }

    // Admin - Add Prediction Page
    @GetMapping("/addPrediction")
    public String addPrediction(Model model) {

        model.addAttribute(
                "prediction",
                new Prediction());

        model.addAttribute(
                "students",
                studentService.getAllStudents());

        return "add-prediction";
    }

    // Admin - Save Prediction
    @PostMapping("/savePrediction")
    public String savePrediction(
            @ModelAttribute Prediction prediction,
            @RequestParam Long studentId,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {

        Student student =
                studentService.getStudentById(studentId).get();

        prediction.setStudent(student);

        double overall =
                (prediction.getMarks()
                + prediction.getAttendance()
                + prediction.getAssignmentMarks()
                + prediction.getQuizMarks()) / 4;

        prediction.setOverall(overall);

        if (overall >= 85) {

            prediction.setPrediction("Excellent");

        } else if (overall >= 70) {

            prediction.setPrediction("Good");

        } else if (overall >= 50) {

            prediction.setPrediction("Average");

        } else {

            prediction.setPrediction("Needs Improvement");

        }

        predictionService.savePrediction(prediction);
        if (prediction.getStudent() != null) {
            notificationService.addNotification("Prediction Generated: " + prediction.getPrediction() + " (Overall Score: " + String.format("%.1f", prediction.getOverall()) + "%)", prediction.getStudent());
            activityLogService.logActivity("ADMIN", "Prediction Generated: Student " + prediction.getStudent().getName() + ", Rating: " + prediction.getPrediction());
            
            if ("Needs Improvement".equals(prediction.getPrediction())) {
                boolean emailSent = emailService.sendPredictionAlertEmail(prediction.getStudent().getEmail(), prediction.getStudent().getName(), prediction.getPrediction(), prediction.getOverall());
                if (emailSent) {
                    redirectAttributes.addFlashAttribute("success_email", "Prediction alert email sent successfully.");
                } else {
                    redirectAttributes.addFlashAttribute("error_email", "Failed to send prediction alert email.");
                }
            }
        }

        return "redirect:/prediction";
    }

    // Admin - Delete Prediction
    @GetMapping("/deletePrediction/{id}")
    public String deletePrediction(@PathVariable Long id) {

        predictionService.deletePrediction(id);

        return "redirect:/prediction";
    }

    // Student - My Prediction
    @GetMapping("/myPrediction")
    public String myPrediction(Authentication authentication,
                               Model model) {

        String email = authentication.getName();

        Student student =
                studentService.getStudentByEmail(email).orElse(null);

        if (student == null) {

            return "redirect:/login";

        }

        List<Prediction> list =
                predictionService.getStudentPredictions(student.getId());

        model.addAttribute("prediction", list);

        return "my-prediction";
    }

}