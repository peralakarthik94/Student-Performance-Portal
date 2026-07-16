package com.programmingAPI.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.programmingAPI.entity.*;
import com.programmingAPI.service.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class SearchEverywhereController {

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

    @GetMapping("/admin/search-everywhere")
    @ResponseBody
    public SearchResponse searchEverywhere(@RequestParam("q") String query) {
        String q = query.toLowerCase().trim();
        SearchResponse response = new SearchResponse();

        if (q.isEmpty()) {
            return response;
        }

        // 1. Search Students
        List<Student> students = studentService.getAllStudents();
        response.setStudents(students.stream()
                .filter(s -> s.getName().toLowerCase().contains(q)
                        || s.getEmail().toLowerCase().contains(q)
                        || s.getDepartment().toLowerCase().contains(q)
                        || String.valueOf(s.getYear()).contains(q))
                .map(s -> new StudentDTO(s.getId(), s.getName(), s.getEmail(), s.getDepartment(), s.getYear()))
                .collect(Collectors.toList()));

        // 2. Search Marks
        List<Marks> marks = marksService.getAllMarks();
        response.setMarks(marks.stream()
                .filter(m -> m.getSubject().toLowerCase().contains(q)
                        || m.getExamType().toLowerCase().contains(q)
                        || (m.getStudent() != null && (m.getStudent().getName().toLowerCase().contains(q) || m.getStudent().getEmail().toLowerCase().contains(q))))
                .map(m -> new MarksDTO(m.getId(), m.getStudent() != null ? m.getStudent().getName() : "N/A", m.getSubject(), m.getMarks(), m.getMaxMarks(), m.getExamType()))
                .collect(Collectors.toList()));

        // 3. Search Attendance
        List<Attendance> attendance = attendanceService.getAllAttendance();
        response.setAttendance(attendance.stream()
                .filter(a -> (a.getStudent() != null && (a.getStudent().getName().toLowerCase().contains(q) || a.getStudent().getEmail().toLowerCase().contains(q)))
                        || String.format("%.1f", a.getPercentage()).contains(q))
                .map(a -> new AttendanceDTO(a.getId(), a.getStudent() != null ? a.getStudent().getName() : "N/A", a.getAttendedClasses(), a.getTotalClasses(), a.getPercentage()))
                .collect(Collectors.toList()));

        // 4. Search Assignments
        List<Assignment> assignments = assignmentService.getAllAssignments();
        response.setAssignments(assignments.stream()
                .filter(a -> a.getTitle().toLowerCase().contains(q)
                        || (a.getStudent() != null && (a.getStudent().getName().toLowerCase().contains(q) || a.getStudent().getEmail().toLowerCase().contains(q))))
                .map(a -> new AssignmentDTO(a.getId(), a.getStudent() != null ? a.getStudent().getName() : "N/A", a.getTitle(), a.getMarksObtained(), a.getMaxMarks()))
                .collect(Collectors.toList()));

        // 5. Search Quizzes
        List<Quiz> quizzes = quizService.getAllQuiz();
        response.setQuizzes(quizzes.stream()
                .filter(qz -> qz.getTitle().toLowerCase().contains(q)
                        || (qz.getStudent() != null && (qz.getStudent().getName().toLowerCase().contains(q) || qz.getStudent().getEmail().toLowerCase().contains(q))))
                .map(qz -> new QuizDTO(qz.getId(), qz.getStudent() != null ? qz.getStudent().getName() : "N/A", qz.getTitle(), qz.getMarksObtained(), qz.getMaxMarks()))
                .collect(Collectors.toList()));

        // 6. Search Predictions
        List<Prediction> predictions = predictionService.getAllPredictions();
        response.setPredictions(predictions.stream()
                .filter(p -> p.getPrediction().toLowerCase().contains(q)
                        || (p.getStudent() != null && (p.getStudent().getName().toLowerCase().contains(q) || p.getStudent().getEmail().toLowerCase().contains(q))))
                .map(p -> new PredictionDTO(p.getId(), p.getStudent() != null ? p.getStudent().getName() : "N/A", p.getPrediction(), p.getOverall()))
                .collect(Collectors.toList()));

        return response;
    }

    // Response and DTO Wrappers for clean JSON response
    public static class SearchResponse {
        private List<StudentDTO> students = new ArrayList<>();
        private List<MarksDTO> marks = new ArrayList<>();
        private List<AttendanceDTO> attendance = new ArrayList<>();
        private List<AssignmentDTO> assignments = new ArrayList<>();
        private List<QuizDTO> quizzes = new ArrayList<>();
        private List<PredictionDTO> predictions = new ArrayList<>();

        public List<StudentDTO> getStudents() { return students; }
        public void setStudents(List<StudentDTO> students) { this.students = students; }

        public List<MarksDTO> getMarks() { return marks; }
        public void setMarks(List<MarksDTO> marks) { this.marks = marks; }

        public List<AttendanceDTO> getAttendance() { return attendance; }
        public void setAttendance(List<AttendanceDTO> attendance) { this.attendance = attendance; }

        public List<AssignmentDTO> getAssignments() { return assignments; }
        public void setAssignments(List<AssignmentDTO> assignments) { this.assignments = assignments; }

        public List<QuizDTO> getQuizzes() { return quizzes; }
        public void setQuizzes(List<QuizDTO> quizzes) { this.quizzes = quizzes; }

        public List<PredictionDTO> getPredictions() { return predictions; }
        public void setPredictions(List<PredictionDTO> predictions) { this.predictions = predictions; }
    }

    public static class StudentDTO {
        private Long id;
        private String name;
        private String email;
        private String department;
        private int year;

        public StudentDTO(Long id, String name, String email, String department, int year) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.department = department;
            this.year = year;
        }

        public Long getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getDepartment() { return department; }
        public int getYear() { return year; }
    }

    public static class MarksDTO {
        private Long id;
        private String studentName;
        private String subject;
        private double marks;
        private double maxMarks;
        private String examType;

        public MarksDTO(Long id, String studentName, String subject, double marks, double maxMarks, String examType) {
            this.id = id;
            this.studentName = studentName;
            this.subject = subject;
            this.marks = marks;
            this.maxMarks = maxMarks;
            this.examType = examType;
        }

        public Long getId() { return id; }
        public String getStudentName() { return studentName; }
        public String getSubject() { return subject; }
        public double getMarks() { return marks; }
        public double getMaxMarks() { return maxMarks; }
        public String getExamType() { return examType; }
    }

    public static class AttendanceDTO {
        private Long id;
        private String studentName;
        private int attendedClasses;
        private int totalClasses;
        private double percentage;

        public AttendanceDTO(Long id, String studentName, int attendedClasses, int totalClasses, double percentage) {
            this.id = id;
            this.studentName = studentName;
            this.attendedClasses = attendedClasses;
            this.totalClasses = totalClasses;
            this.percentage = percentage;
        }

        public Long getId() { return id; }
        public String getStudentName() { return studentName; }
        public int getAttendedClasses() { return attendedClasses; }
        public int getTotalClasses() { return totalClasses; }
        public double getPercentage() { return percentage; }
    }

    public static class AssignmentDTO {
        private Long id;
        private String studentName;
        private String title;
        private double marksObtained;
        private double maxMarks;

        public AssignmentDTO(Long id, String studentName, String title, double marksObtained, double maxMarks) {
            this.id = id;
            this.studentName = studentName;
            this.title = title;
            this.marksObtained = marksObtained;
            this.maxMarks = maxMarks;
        }

        public Long getId() { return id; }
        public String getStudentName() { return studentName; }
        public String getTitle() { return title; }
        public double getMarksObtained() { return marksObtained; }
        public double getMaxMarks() { return maxMarks; }
    }

    public static class QuizDTO {
        private Long id;
        private String studentName;
        private String title;
        private double marksObtained;
        private double maxMarks;

        public QuizDTO(Long id, String studentName, String title, double marksObtained, double maxMarks) {
            this.id = id;
            this.studentName = studentName;
            this.title = title;
            this.marksObtained = marksObtained;
            this.maxMarks = maxMarks;
        }

        public Long getId() { return id; }
        public String getStudentName() { return studentName; }
        public String getTitle() { return title; }
        public double getMarksObtained() { return marksObtained; }
        public double getMaxMarks() { return maxMarks; }
    }

    public static class PredictionDTO {
        private Long id;
        private String studentName;
        private String prediction;
        private double overall;

        public PredictionDTO(Long id, String studentName, String prediction, double overall) {
            this.id = id;
            this.studentName = studentName;
            this.prediction = prediction;
            this.overall = overall;
        }

        public Long getId() { return id; }
        public String getStudentName() { return studentName; }
        public String getPrediction() { return prediction; }
        public double getOverall() { return overall; }
    }
}
