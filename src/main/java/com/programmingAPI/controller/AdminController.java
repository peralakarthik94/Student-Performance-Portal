package com.programmingAPI.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.programmingAPI.service.StudentService;
import com.programmingAPI.service.MarksService;
import com.programmingAPI.service.AttendanceService;
import com.programmingAPI.service.AssignmentService;
import com.programmingAPI.service.QuizService;
import com.programmingAPI.service.PredictionService;
import com.programmingAPI.entity.Student;
import com.programmingAPI.entity.Marks;
import com.programmingAPI.entity.Attendance;
import com.programmingAPI.entity.Prediction;

import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Controller
public class AdminController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private MarksService marksService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private AssignmentService assignmentService;

    @Autowired
    private QuizService quizService;

    @Autowired
    private PredictionService predictionService;

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        List<Student> students = studentService.getAllStudents();
        int totalStudents = students.size();
        
        List<Prediction> predictions = predictionService.getAllPredictions();
        int totalPredictions = predictions.size();
        
        long excellentCount = predictions.stream().filter(p -> "Excellent".equalsIgnoreCase(p.getPrediction())).count();
        long goodCount = predictions.stream().filter(p -> "Good".equalsIgnoreCase(p.getPrediction())).count();
        long averageCount = predictions.stream().filter(p -> "Average".equalsIgnoreCase(p.getPrediction())).count();
        long atRiskCount = predictions.stream().filter(p -> "At Risk".equalsIgnoreCase(p.getPrediction())).count();

        // Calculate average mark
        List<Marks> marksList = marksService.getAllMarks();
        double avgMark = 0.0;
        if (!marksList.isEmpty()) {
            double total = marksList.stream().mapToDouble(m -> (m.getMarks() * 100.0) / m.getMaxMarks()).sum();
            avgMark = total / marksList.size();
        }

        // Calculate average attendance
        List<Attendance> attendanceList = attendanceService.getAllAttendance();
        double avgAttendance = 0.0;
        if (!attendanceList.isEmpty()) {
            double totalAttendance = attendanceList.stream().mapToDouble(Attendance::getPercentage).sum();
            avgAttendance = totalAttendance / attendanceList.size();
        }

        // Feature 7 counts
        int totalAssignments = assignmentService.getAllAssignments().size();
        int totalQuizzes = quizService.getAllQuiz().size();

        // Feature 9 Toppers: Top 5 Performers
        List<TopperDTO> toppers = new ArrayList<>();
        for (Student s : students) {
            List<Marks> studentMarks = marksService.getMarksByStudentId(s.getId());
            double studentAvg = 0.0;
            if (!studentMarks.isEmpty()) {
                studentAvg = studentMarks.stream().mapToDouble(m -> (m.getMarks() * 100.0) / m.getMaxMarks()).average().orElse(0.0);
            }
            
            // Find prediction
            List<Prediction> studentPreds = predictionService.getStudentPredictions(s.getId());
            String studentPred = studentPreds.isEmpty() ? "None" : studentPreds.get(studentPreds.size() - 1).getPrediction();
            
            toppers.add(new TopperDTO(s.getName(), studentAvg, studentPred, s.getDepartment()));
        }

        // Sort descending by average marks and limit to 5
        List<TopperDTO> top5Toppers = toppers.stream()
                .sorted((t1, t2) -> Double.compare(t2.getAverage(), t1.getAverage()))
                .limit(5)
                .collect(Collectors.toList());

        model.addAttribute("totalStudents", totalStudents);
        model.addAttribute("totalPredictions", totalPredictions);
        model.addAttribute("excellentCount", excellentCount);
        model.addAttribute("goodCount", goodCount);
        model.addAttribute("averageCount", averageCount);
        model.addAttribute("atRiskCount", atRiskCount);
        model.addAttribute("avgMark", avgMark);
        model.addAttribute("avgAttendance", avgAttendance);
        model.addAttribute("totalAssignments", totalAssignments);
        model.addAttribute("totalQuizzes", totalQuizzes);
        model.addAttribute("toppers", top5Toppers);

        return "admin-dashboard";
    }

    public static class TopperDTO {
        private String name;
        private double average;
        private String prediction;
        private String department;

        public TopperDTO(String name, double average, String prediction, String department) {
            this.name = name;
            this.average = average;
            this.prediction = prediction;
            this.department = department;
        }

        public String getName() {
            return name;
        }

        public double getAverage() {
            return average;
        }

        public String getPrediction() {
            return prediction;
        }

        public String getDepartment() {
            return department;
        }
    }
}