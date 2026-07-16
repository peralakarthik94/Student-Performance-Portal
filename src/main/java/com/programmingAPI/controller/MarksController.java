package com.programmingAPI.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.programmingAPI.entity.Marks;
import com.programmingAPI.entity.Student;
import com.programmingAPI.service.MarksService;
import com.programmingAPI.service.StudentService;
import com.programmingAPI.service.NotificationService;

@Controller
public class MarksController {

    private final MarksService marksService;
    private final StudentService studentService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private com.programmingAPI.service.ActivityLogService activityLogService;

    public MarksController(MarksService marksService, StudentService studentService) {
        this.marksService = marksService;
        this.studentService = studentService;
    }

    @GetMapping("/addMarks")
    public String addMarksPage(@RequestParam(value = "studentId", required = false) Long studentId, Model model) {

        Marks marks = new Marks();
        if (studentId != null) {
            studentService.getStudentById(studentId).ifPresent(marks::setStudent);
        }
        model.addAttribute("marks", marks);
        model.addAttribute("students", studentService.getAllStudents());

        return "add-marks";
    }

    @PostMapping("/saveMarks")
    public String saveMarks(@ModelAttribute Marks marks) {

        marksService.saveMarks(marks);
        if (marks.getStudent() != null) {
            notificationService.addNotification("Marks Updated: " + marks.getSubject() + " - " + marks.getMarks() + "/" + marks.getMaxMarks() + " (" + marks.getExamType() + ")", marks.getStudent());
            activityLogService.logActivity("ADMIN", "Marks Added: Student " + marks.getStudent().getName() + ", Subject: " + marks.getSubject());
        }

        return "redirect:/viewMarks";
    }

    @GetMapping("/viewMarks")
    public String viewMarks(Model model) {

        List<Marks> marksList = marksService.getAllMarks();

        model.addAttribute("marksList", marksList);

        return "view-marks";
    }

    @GetMapping("/editMarks/{id}")
    public String editMarks(@PathVariable Long id, Model model) {

        Optional<Marks> marks = marksService.getMarksById(id);

        if (marks.isPresent()) {

            model.addAttribute("marks", marks.get());
            model.addAttribute("students", studentService.getAllStudents());

            return "add-marks";
        }

        return "redirect:/viewMarks";
    }

    @GetMapping("/deleteMarks/{id}")
    public String deleteMarks(@PathVariable Long id) {

        marksService.deleteMarks(id);

        return "redirect:/viewMarks";
    }
}