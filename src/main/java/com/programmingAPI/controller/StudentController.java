package com.programmingAPI.controller;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.programmingAPI.entity.Marks;
import com.programmingAPI.entity.Student;
import com.programmingAPI.entity.User;
import com.programmingAPI.entity.Attendance;
import com.programmingAPI.entity.Assignment;
import com.programmingAPI.entity.Quiz;
import com.programmingAPI.entity.Prediction;
import com.programmingAPI.entity.Notification;
import com.programmingAPI.entity.UpcomingEvent;

import com.programmingAPI.service.StudentService;
import com.programmingAPI.service.MarksService;
import com.programmingAPI.service.AttendanceService;
import com.programmingAPI.service.AssignmentService;
import com.programmingAPI.service.QuizService;
import com.programmingAPI.service.PredictionService;
import com.programmingAPI.service.NotificationService;
import com.programmingAPI.service.UserService;
import com.programmingAPI.service.ActivityLogService;
import com.programmingAPI.service.EmailService;
import com.programmingAPI.service.UpcomingEventService;

import jakarta.servlet.http.HttpServletResponse;

// OpenPDF imports
import com.lowagie.text.Document;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Phrase;

@Controller
public class StudentController {

    private final StudentService studentService;
    private final MarksService marksService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private AssignmentService assignmentService;

    @Autowired
    private QuizService quizService;

    @Autowired
    private PredictionService predictionService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    @Autowired
    private ActivityLogService activityLogService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private UpcomingEventService upcomingEventService;

    public StudentController(StudentService studentService, MarksService marksService) {
        this.studentService = studentService;
        this.marksService = marksService;
    }

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            if (isAdmin) {
                return "redirect:/admin/dashboard";
            } else {
                return "redirect:/dashboard";
            }
        }
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        if (authentication == null) {
            return "redirect:/login";
        }

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (isAdmin) {
            return "redirect:/admin/dashboard";
        }

        String email = authentication.getName();
        Student student = studentService.getStudentByEmail(email).orElse(null);

        if (student == null) {
            return "redirect:/login";
        }

        // Log last login
        student.setLastLogin(java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        studentService.saveStudent(student);

        // Fetch logs for the student
        List<Marks> marksList = marksService.getMarksByStudentId(student.getId());
        List<Attendance> attendanceList = attendanceService.getStudentAttendance(student.getId());
        List<Assignment> assignmentList = assignmentService.getStudentAssignments(student.getId());
        List<Quiz> quizList = quizService.getStudentQuiz(student.getId());
        List<Prediction> predictions = predictionService.getStudentPredictions(student.getId());

        // Calculate averages
        double avgMarks = marksList.isEmpty() ? 0.0 : marksList.stream().mapToDouble(m -> (m.getMarks() * 100.0) / m.getMaxMarks()).average().orElse(0.0);
        double avgAttendance = attendanceList.isEmpty() ? 0.0 : attendanceList.stream().mapToDouble(Attendance::getPercentage).average().orElse(0.0);
        double avgAssignment = assignmentList.isEmpty() ? 0.0 : assignmentList.stream().mapToDouble(Assignment::getPercentage).average().orElse(0.0);
        double avgQuiz = quizList.isEmpty() ? 0.0 : quizList.stream().mapToDouble(Quiz::getPercentage).average().orElse(0.0);
        
        String latestPrediction = predictions.isEmpty() ? "No Prediction Computed" : predictions.get(predictions.size() - 1).getPrediction();
        List<String> suggestions = calculateAiSuggestions(avgMarks, avgAttendance, avgAssignment, avgQuiz, latestPrediction);

        // Load notifications & badges
        List<Notification> notifications = notificationService.getVisibleNotifications(student);
        long unreadCount = notificationService.getUnreadNotificationCount(student);

        // Load upcoming future events
        List<UpcomingEvent> events = upcomingEventService.getFutureEvents();

        // Add helper class to Thymeleaf to verify read status
        model.addAttribute("notificationService", notificationService);
        
        model.addAttribute("student", student);
        model.addAttribute("avgMarks", avgMarks);
        model.addAttribute("avgAttendance", avgAttendance);
        model.addAttribute("avgAssignment", avgAssignment);
        model.addAttribute("avgQuiz", avgQuiz);
        model.addAttribute("prediction", latestPrediction);
        model.addAttribute("suggestions", suggestions);
        
        model.addAttribute("notifications", notifications);
        model.addAttribute("unreadCount", unreadCount);
        model.addAttribute("events", events);

        // Log Student dashboard visit (feature 5 log)
        activityLogService.logActivity(email, "Student Logged In / Viewed Dashboard");

        // Chart.js helpers
        model.addAttribute("subjectLabels", marksList.stream().map(Marks::getSubject).collect(Collectors.toList()));
        model.addAttribute("subjectMarks", marksList.stream().map(m -> (m.getMarks() * 100.0) / m.getMaxMarks()).collect(Collectors.toList()));

        return "index";
    }

    @GetMapping("/myProfile")
    public String myProfile(Authentication authentication, Model model) {
        if (authentication == null) {
            return "redirect:/login";
        }
        String email = authentication.getName();
        Student student = studentService.getStudentByEmail(email).orElse(null);
        if (student == null) {
            return "redirect:/login";
        }
        model.addAttribute("student", student);
        return "my-profile";
    }

    @PostMapping("/myProfile/save")
    public String saveMyProfile(@ModelAttribute Student student, Authentication authentication, Model model) {
        if (authentication == null) {
            return "redirect:/login";
        }
        String email = authentication.getName();
        Student existingStudent = studentService.getStudentByEmail(email).orElse(null);
        if (existingStudent == null) {
            return "redirect:/login";
        }

        // Validate password
        if (student.getPassword() == null || student.getPassword().length() < 6) {
            model.addAttribute("error", "Password must be at least 6 characters.");
            model.addAttribute("student", student);
            return "my-profile";
        }

        boolean passwordChanged = !existingStudent.getPassword().equals(student.getPassword());

        // Update fields
        existingStudent.setName(student.getName());
        existingStudent.setDepartment(student.getDepartment());
        existingStudent.setPassword(student.getPassword());
        if (student.getProfilePhoto() != null && !student.getProfilePhoto().isEmpty()) {
            existingStudent.setProfilePhoto(student.getProfilePhoto());
        }

        studentService.saveStudent(existingStudent);

        // Update corresponding User record if present
        Optional<User> userOpt = userService.getUserByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setName(student.getName());
            user.setPassword(student.getPassword());
            userService.saveUser(user);
        }

        activityLogService.logActivity(email, "Student Profile Updated");

        if (passwordChanged) {
            activityLogService.logActivity(email, "Password Changed via Profile Edit");
            emailService.sendPasswordChangeEmail(email, existingStudent.getName());
        }

        model.addAttribute("success", true);
        model.addAttribute("student", existingStudent);
        return "my-profile";
    }

    @GetMapping("/notifications/read/{id}")
    public String markNotificationAsRead(@PathVariable Long id, Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        String email = authentication.getName();
        Student student = studentService.getStudentByEmail(email).orElse(null);
        Notification notification = notificationService.getNotificationById(id);
        if (student != null && notification != null) {
            notificationService.markAsRead(student, notification);
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/addStudent")
    public String addStudentPage(Model model) {
        model.addAttribute("student", new Student());
        return "add-student";
    }

    @PostMapping("/saveStudent")
    public String saveStudent(@ModelAttribute Student student) {
        boolean isNew = student.getId() == null;
        if (student.getRegistrationDate() == null || student.getRegistrationDate().isEmpty()) {
            student.setRegistrationDate(java.time.LocalDate.now().toString());
        }
        studentService.saveStudent(student);
        
        // Log CRUD event
        if (isNew) {
            activityLogService.logActivity("ADMIN", "Created Student Profile: " + student.getEmail());
            emailService.sendWelcomeEmail(student.getEmail(), student.getName());
        } else {
            activityLogService.logActivity("ADMIN", "Updated Student Profile: " + student.getEmail());
        }

        return "redirect:/viewStudents";
    }

    @GetMapping("/viewStudents")
    public String viewStudents(Model model) {
        List<Student> students = studentService.getAllStudents();
        model.addAttribute("students", students);
        return "view-students";
    }

    @GetMapping("/editStudent/{id}")
    public String editStudent(@PathVariable Long id, Model model) {
        Optional<Student> student = studentService.getStudentById(id);
        if (student.isPresent()) {
            model.addAttribute("student", student.get());
            return "add-student";
        }
        return "redirect:/viewStudents";
    }

    @GetMapping("/deleteStudent/{id}")
    public String deleteStudent(@PathVariable Long id) {
        Optional<Student> studentOpt = studentService.getStudentById(id);
        studentService.deleteStudent(id);
        studentOpt.ifPresent(student -> activityLogService.logActivity("ADMIN", "Deleted Student Profile: " + student.getEmail()));
        return "redirect:/viewStudents";
    }

    @GetMapping("/searchStudent")
    public String searchStudent(@RequestParam("name") String name, Model model) {
        List<Student> students = studentService.searchStudents(name);
        model.addAttribute("students", students);
        return "view-students";
    }

    @GetMapping("/performance")
    public String viewLoggedPerformance(Authentication authentication, Model model) {
        String email = authentication.getName();
        Student student = studentService.getStudentByEmail(email).orElse(null);
        if (student == null) {
            return "redirect:/login";
        }

        List<Marks> marksList = marksService.getMarksByStudentId(student.getId());
        List<Attendance> attendanceList = attendanceService.getStudentAttendance(student.getId());
        List<Assignment> assignmentList = assignmentService.getStudentAssignments(student.getId());
        List<Quiz> quizList = quizService.getStudentQuiz(student.getId());
        List<Prediction> predictions = predictionService.getStudentPredictions(student.getId());

        double avgMarks = marksList.isEmpty() ? 0.0 : marksList.stream().mapToDouble(m -> (m.getMarks() * 100.0) / m.getMaxMarks()).average().orElse(0.0);
        double avgAttendance = attendanceList.isEmpty() ? 0.0 : attendanceList.stream().mapToDouble(Attendance::getPercentage).average().orElse(0.0);
        double avgAssignment = assignmentList.isEmpty() ? 0.0 : assignmentList.stream().mapToDouble(Assignment::getPercentage).average().orElse(0.0);
        double avgQuiz = quizList.isEmpty() ? 0.0 : quizList.stream().mapToDouble(Quiz::getPercentage).average().orElse(0.0);
        
        String latestPrediction = predictions.isEmpty() ? "No Prediction Computed" : predictions.get(predictions.size() - 1).getPrediction();
        List<String> suggestions = calculateAiSuggestions(avgMarks, avgAttendance, avgAssignment, avgQuiz, latestPrediction);

        model.addAttribute("student", student);
        model.addAttribute("marksList", marksList);
        model.addAttribute("avgMarks", avgMarks);
        model.addAttribute("avgAttendance", avgAttendance);
        model.addAttribute("prediction", latestPrediction);
        model.addAttribute("suggestions", suggestions);

        return "performance";
    }

    @GetMapping("/performance/{id}")
    public String viewPerformanceById(@PathVariable Long id, Model model) {
        Student student = studentService.getStudentById(id).orElse(null);
        if (student == null) {
            return "redirect:/viewStudents";
        }
        List<Marks> marksList = marksService.getMarksByStudentId(student.getId());
        List<Attendance> attendanceList = attendanceService.getStudentAttendance(student.getId());
        List<Assignment> assignmentList = assignmentService.getStudentAssignments(student.getId());
        List<Quiz> quizList = quizService.getStudentQuiz(student.getId());
        List<Prediction> predictions = predictionService.getStudentPredictions(student.getId());

        double avgMarks = marksList.isEmpty() ? 0.0 : marksList.stream().mapToDouble(m -> (m.getMarks() * 100.0) / m.getMaxMarks()).average().orElse(0.0);
        double avgAttendance = attendanceList.isEmpty() ? 0.0 : attendanceList.stream().mapToDouble(Attendance::getPercentage).average().orElse(0.0);
        double avgAssignment = assignmentList.isEmpty() ? 0.0 : assignmentList.stream().mapToDouble(Assignment::getPercentage).average().orElse(0.0);
        double avgQuiz = quizList.isEmpty() ? 0.0 : quizList.stream().mapToDouble(Quiz::getPercentage).average().orElse(0.0);
        
        String latestPrediction = predictions.isEmpty() ? "No Prediction Computed" : predictions.get(predictions.size() - 1).getPrediction();
        List<String> suggestions = calculateAiSuggestions(avgMarks, avgAttendance, avgAssignment, avgQuiz, latestPrediction);

        model.addAttribute("student", student);
        model.addAttribute("marksList", marksList);
        model.addAttribute("avgMarks", avgMarks);
        model.addAttribute("avgAttendance", avgAttendance);
        model.addAttribute("prediction", latestPrediction);
        model.addAttribute("suggestions", suggestions);

        return "performance";
    }

    @GetMapping({"/performance/download", "/performance/download/{id}"})
    public void downloadPdfReport(@PathVariable(value = "id", required = false) Long id,
                                  Authentication authentication,
                                  HttpServletResponse response) throws Exception {
        Student student = null;
        if (id != null) {
            student = studentService.getStudentById(id).orElse(null);
        } else if (authentication != null) {
            String email = authentication.getName();
            student = studentService.getStudentByEmail(email).orElse(null);
        }

        if (student == null) {
            response.sendRedirect("/login");
            return;
        }

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=Student_Report_" + student.getName().replace(" ", "_") + ".pdf");

        List<Marks> marksList = marksService.getMarksByStudentId(student.getId());
        List<Attendance> attendanceList = attendanceService.getStudentAttendance(student.getId());
        List<Assignment> assignmentList = assignmentService.getStudentAssignments(student.getId());
        List<Quiz> quizList = quizService.getStudentQuiz(student.getId());
        List<Prediction> predictions = predictionService.getStudentPredictions(student.getId());

        double avgMarks = marksList.isEmpty() ? 0.0 : marksList.stream().mapToDouble(m -> (m.getMarks() * 100.0) / m.getMaxMarks()).average().orElse(0.0);
        double avgAttendance = attendanceList.isEmpty() ? 0.0 : attendanceList.stream().mapToDouble(Attendance::getPercentage).average().orElse(0.0);
        double avgAssignment = assignmentList.isEmpty() ? 0.0 : assignmentList.stream().mapToDouble(Assignment::getPercentage).average().orElse(0.0);
        double avgQuiz = quizList.isEmpty() ? 0.0 : quizList.stream().mapToDouble(Quiz::getPercentage).average().orElse(0.0);
        String finalPrediction = predictions.isEmpty() ? "No Prediction Computed" : predictions.get(predictions.size() - 1).getPrediction();

        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, java.awt.Color.decode("#1a365d"));
        Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, java.awt.Color.decode("#2b6cb0"));
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, java.awt.Color.BLACK);
        Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 9, java.awt.Color.BLACK);

        document.add(new Paragraph("STUDENT ACADEMIC PERFORMANCE REPORT", titleFont));
        document.add(new Paragraph("Date Generated: " + java.time.LocalDate.now().toString(), valueFont));
        document.add(new Paragraph("---------------------------------------------------------------------------------------------------------------------------------", valueFont));
        document.add(new Paragraph("\n"));

        document.add(new Paragraph("I. STUDENT DETAILS", subTitleFont));
        document.add(new Paragraph("\n"));

        PdfPTable infoTable = new PdfPTable(2);
        infoTable.setWidthPercentage(100);
        infoTable.setSpacingBefore(5f);
        infoTable.setSpacingAfter(15f);

        infoTable.addCell(new PdfPCell(new Phrase("Student Name", labelFont)));
        infoTable.addCell(new PdfPCell(new Phrase(student.getName(), valueFont)));
        infoTable.addCell(new PdfPCell(new Phrase("Email Address", labelFont)));
        infoTable.addCell(new PdfPCell(new Phrase(student.getEmail(), valueFont)));
        infoTable.addCell(new PdfPCell(new Phrase("Department", labelFont)));
        infoTable.addCell(new PdfPCell(new Phrase(student.getDepartment(), valueFont)));
        infoTable.addCell(new PdfPCell(new Phrase("Academic Year", labelFont)));
        infoTable.addCell(new PdfPCell(new Phrase("Year " + student.getYear(), valueFont)));
        infoTable.addCell(new PdfPCell(new Phrase("Student ID", labelFont)));
        infoTable.addCell(new PdfPCell(new Phrase(student.getId().toString(), valueFont)));
        document.add(infoTable);

        document.add(new Paragraph("II. OVERALL PERFORMANCE METRICS", subTitleFont));
        document.add(new Paragraph("\n"));

        PdfPTable summaryTable = new PdfPTable(5);
        summaryTable.setWidthPercentage(100);
        summaryTable.setSpacingBefore(5f);
        summaryTable.setSpacingAfter(15f);

        summaryTable.addCell(new PdfPCell(new Phrase("Average Marks", labelFont)));
        summaryTable.addCell(new PdfPCell(new Phrase("Attendance Rate", labelFont)));
        summaryTable.addCell(new PdfPCell(new Phrase("Assignment Avg", labelFont)));
        summaryTable.addCell(new PdfPCell(new Phrase("Quiz Avg", labelFont)));
        summaryTable.addCell(new PdfPCell(new Phrase("AI Risk Prediction", labelFont)));

        summaryTable.addCell(new PdfPCell(new Phrase(String.format("%.1f%%", avgMarks), valueFont)));
        summaryTable.addCell(new PdfPCell(new Phrase(String.format("%.1f%%", avgAttendance), valueFont)));
        summaryTable.addCell(new PdfPCell(new Phrase(String.format("%.1f%%", avgAssignment), valueFont)));
        summaryTable.addCell(new PdfPCell(new Phrase(String.format("%.1f%%", avgQuiz), valueFont)));
        summaryTable.addCell(new PdfPCell(new Phrase(finalPrediction, valueFont)));
        document.add(summaryTable);

        document.add(new Paragraph("III. SUBJECT-WISE GRADES", subTitleFont));
        document.add(new Paragraph("\n"));

        PdfPTable marksTable = new PdfPTable(3);
        marksTable.setWidthPercentage(100);
        marksTable.setSpacingBefore(5f);
        marksTable.setSpacingAfter(15f);

        marksTable.addCell(new PdfPCell(new Phrase("Subject Name", labelFont)));
        marksTable.addCell(new PdfPCell(new Phrase("Semester", labelFont)));
        marksTable.addCell(new PdfPCell(new Phrase("Marks Obtained", labelFont)));

        for (Marks m : marksList) {
            marksTable.addCell(new PdfPCell(new Phrase(m.getSubject(), valueFont)));
            marksTable.addCell(new PdfPCell(new Phrase("Semester " + m.getSemester(), valueFont)));
            marksTable.addCell(new PdfPCell(new Phrase(m.getMarks() + "/" + m.getMaxMarks(), valueFont)));
        }
        document.add(marksTable);

        document.add(new Paragraph("\n"));
        document.add(new Paragraph("---------------------------------------------------------------------------------------------------------------------------------", valueFont));
        document.add(new Paragraph("Student Performance Portal Academic Report - Confidential Document", valueFont));

        document.close();
    }

    private List<String> calculateAiSuggestions(double avgMarks, double avgAttendance, double avgAssignment, double avgQuiz, String prediction) {
        List<String> suggestions = new java.util.ArrayList<>();
        if (avgAttendance < 75.0) {
            suggestions.add("Increase Attendance: Attend classes regularly to get above the 75% threshold.");
        }
        if (avgMarks < 60.0) {
            suggestions.add("Improve Exam Score: Focus on weak subject areas and revise key chapters.");
        }
        if (avgAssignment < 60.0) {
            suggestions.add("Submit Assignments: Keep track of assignment deadlines and check submissions.");
        }
        if (avgQuiz < 60.0) {
            suggestions.add("Improve Quiz Score: Practice short quiz questions and review previous mistakes.");
        }
        if ("At Risk".equalsIgnoreCase(prediction)) {
            suggestions.add("Practice Programming: Schedule a counseling meeting with your tutor immediately.");
        }
        if (suggestions.isEmpty()) {
            suggestions.add("Excellent overall standings! Maintain your standard and explore advanced programming concepts.");
        }
        return suggestions;
    }

    private String calculateGrade(double percentage) {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        return "D";
    }
}