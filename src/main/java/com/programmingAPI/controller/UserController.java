package com.programmingAPI.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

import com.programmingAPI.entity.User;
import com.programmingAPI.entity.Student;
import com.programmingAPI.service.UserService;
import com.programmingAPI.service.StudentService;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private com.programmingAPI.service.ActivityLogService activityLogService;

    @Autowired
    private com.programmingAPI.service.EmailService emailService;

    @GetMapping("/signup")
    public String signupPage(Model model) {

        model.addAttribute("user", new User());

        return "signup";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user,
                               @RequestParam("department") String department,
                               @RequestParam("year") int year) {

        try {

            user.setRole("STUDENT");

            System.out.println("=================================");
            System.out.println("REGISTERING NEW USER");
            System.out.println("Name      : " + user.getName());
            System.out.println("Email     : " + user.getEmail());
            System.out.println("Password  : " + user.getPassword());
            System.out.println("Role      : " + user.getRole());

            userService.saveUser(user);

            System.out.println("✅ User saved successfully.");

            Student student = new Student();
            student.setName(user.getName());
            student.setEmail(user.getEmail());
            student.setPassword(user.getPassword());
            student.setDepartment(department);
            student.setYear(year);
            student.setRegistrationDate(java.time.LocalDate.now().toString());

            studentService.saveStudent(student);

            System.out.println("✅ Student saved successfully.");
            System.out.println("=================================");

            activityLogService.logActivity(user.getEmail(), "Student Registered");
            emailService.sendWelcomeEmail(user.getEmail(), user.getName());

            return "redirect:/login";

        } catch (Exception e) {

            System.out.println("❌ ERROR DURING REGISTRATION");
            e.printStackTrace();

            return "redirect:/signup";
        }
    }
}