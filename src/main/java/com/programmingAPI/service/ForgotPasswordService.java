package com.programmingAPI.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.programmingAPI.entity.Student;
import com.programmingAPI.entity.User;
import com.programmingAPI.repository.StudentRepository;
import com.programmingAPI.repository.UserRepository;

import java.util.Optional;

@Service
public class ForgotPasswordService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    public boolean emailExists(String email) {
        return userRepository.findByEmail(email).isPresent() || studentRepository.findByEmail(email).isPresent();
    }

    public void updatePassword(String email, String newPassword) {
        // Update users table
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setPassword(newPassword);
            userRepository.save(user);
        }

        // Update student table
        Optional<Student> studentOpt = studentRepository.findByEmail(email);
        if (studentOpt.isPresent()) {
            Student student = studentOpt.get();
            student.setPassword(newPassword);
            studentRepository.save(student);
        }
    }
}
