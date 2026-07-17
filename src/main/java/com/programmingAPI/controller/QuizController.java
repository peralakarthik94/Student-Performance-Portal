package com.programmingAPI.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.programmingAPI.entity.Quiz;
import com.programmingAPI.entity.Student;
import com.programmingAPI.service.QuizService;
import com.programmingAPI.service.StudentService;

@Controller
public class QuizController {

    @Autowired
    private QuizService quizService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private com.programmingAPI.service.NotificationService notificationService;

    @Autowired
    private com.programmingAPI.service.ActivityLogService activityLogService;

    @Autowired
    private com.programmingAPI.service.EmailService emailService;

    @GetMapping("/quiz")
    public String viewQuiz(Model model) {

        List<Quiz> list = quizService.getAllQuiz();

        model.addAttribute("quiz", list);

        return "quiz";
    }

    @GetMapping("/addQuiz")
    public String addQuiz(Model model) {

        model.addAttribute("quiz", new Quiz());

        model.addAttribute("students", studentService.getAllStudents());

        return "add-quiz";
    }

    @PostMapping("/saveQuiz")
    public String saveQuiz(@ModelAttribute Quiz quiz,
                           @RequestParam Long studentId,
                           org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {

        Student student = studentService.getStudentById(studentId).get();

        quiz.setStudent(student);

        double percentage =
                ((double) quiz.getMarksObtained()
                        / quiz.getMaxMarks()) * 100;

        quiz.setPercentage(percentage);

        quizService.saveQuiz(quiz);
        if (quiz.getStudent() != null) {
            notificationService.addNotification("Quiz Added: " + quiz.getTitle() + " - " + quiz.getMarksObtained() + "/" + quiz.getMaxMarks() + " (" + String.format("%.1f", quiz.getPercentage()) + "%)", quiz.getStudent());
            activityLogService.logActivity("ADMIN", "Quiz Added: Student " + quiz.getStudent().getName() + ", Quiz: " + quiz.getTitle());
            boolean emailSent = emailService.sendQuizAlertEmail(quiz.getStudent().getEmail(), quiz.getStudent().getName(), quiz.getTitle(), quiz.getMaxMarks());
            if (emailSent) {
                redirectAttributes.addFlashAttribute("success_email", "Email notification sent successfully.");
            } else {
                redirectAttributes.addFlashAttribute("error_email", "Failed to send email notification.");
            }
        }

        return "redirect:/quiz";
    }

    @GetMapping("/deleteQuiz/{id}")
    public String deleteQuiz(@PathVariable Long id) {

        quizService.deleteQuiz(id);

        return "redirect:/quiz";
    }

    @GetMapping("/myQuiz")
    public String myQuiz(Authentication authentication, Model model) {

        String email = authentication.getName();

        Student student =
                studentService.getStudentByEmail(email).orElse(null);

        if (student == null) {
            return "redirect:/login";
        }

        model.addAttribute(
                "myQuizzes",
                quizService.getStudentQuiz(student.getId())
        );

        return "my-quiz";
    }
}