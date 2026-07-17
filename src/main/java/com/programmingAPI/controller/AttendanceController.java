package com.programmingAPI.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import com.programmingAPI.entity.Attendance;
import com.programmingAPI.entity.Student;
import com.programmingAPI.service.AttendanceService;
import com.programmingAPI.service.StudentService;



@Controller
public class AttendanceController {



    @Autowired
    private AttendanceService attendanceService;



    @Autowired
    private StudentService studentService;

    @Autowired
    private com.programmingAPI.service.NotificationService notificationService;

    @Autowired
    private com.programmingAPI.service.ActivityLogService activityLogService;

    @Autowired
    private com.programmingAPI.service.EmailService emailService;

    @GetMapping("/attendance")
    public String viewAttendance(Model model){


        List<Attendance> list =
                attendanceService.getAllAttendance();


        model.addAttribute("attendance", list);


        return "attendance";

    }



    @GetMapping("/addAttendance")
    public String addAttendance(Model model){


        model.addAttribute("attendance", new Attendance());


        model.addAttribute(
                "students",
                studentService.getAllStudents()
        );


        return "add-attendance";

    }



    @PostMapping("/saveAttendance")
    public String saveAttendance(
            @ModelAttribute Attendance attendance,
            @RequestParam Long studentId,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes){



        Student student =
                studentService.getStudentById(studentId)
                .get();



        attendance.setStudent(student);



        double percentage =
                ((double)attendance.getAttendedClasses()
                /
                attendance.getTotalClasses())*100;



        attendance.setPercentage(percentage);



        attendanceService.saveAttendance(attendance);
        if (attendance.getStudent() != null) {
            notificationService.addNotification("Attendance Updated: " + String.format("%.1f", attendance.getPercentage()) + "% (" + attendance.getAttendedClasses() + "/" + attendance.getTotalClasses() + " classes)", attendance.getStudent());
            activityLogService.logActivity("ADMIN", "Attendance Added: Student " + attendance.getStudent().getName() + ", Rate: " + String.format("%.1f", attendance.getPercentage()) + "%");

            if (percentage < 75.0) {
                boolean emailSent = emailService.sendAttendanceAlertEmail(attendance.getStudent().getEmail(), attendance.getStudent().getName(), percentage);
                if (emailSent) {
                    redirectAttributes.addFlashAttribute("success_email", "Low attendance alert email sent successfully.");
                } else {
                    redirectAttributes.addFlashAttribute("error_email", "Failed to send low attendance alert email.");
                }
            }
        }



        return "redirect:/attendance";

    }



    @GetMapping("/deleteAttendance/{id}")
    public String deleteAttendance(@PathVariable Long id){


        attendanceService.deleteAttendance(id);


        return "redirect:/attendance";

    }
    
    @GetMapping("/myAttendance")
    public String myAttendance(Authentication authentication, Model model) {

        String email = authentication.getName();

        Student student = studentService.getStudentByEmail(email).orElse(null);

        if (student == null) {
            return "redirect:/login";
        }

        List<Attendance> attendanceList =
                attendanceService.getStudentAttendance(student.getId());

        model.addAttribute("myAttendance", attendanceList);
        model.addAttribute("student", student);

        return "my-attendance";
    }

}