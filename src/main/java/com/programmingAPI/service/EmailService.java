package com.programmingAPI.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    public boolean sendEmail(String to, String subject, String htmlContent) {
        if (mailSender == null) {
            System.err.println("✉️ [EMAIL SERVICE] JavaMailSender is not configured. Email to " + to + " was skipped.");
            System.out.println("Subject: " + subject);
            System.out.println("Content: " + htmlContent);
            return false;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            System.out.println("✉️ [EMAIL SERVICE] Email sent successfully to: " + to);
            return true;
        } catch (Exception e) {
            System.err.println("⚠️ [EMAIL SERVICE] Failed to send email to " + to + ": " + e.getMessage());
            System.out.println("Fallback Subject: " + subject);
            System.out.println("Fallback Content preview: " + (htmlContent.length() > 200 ? htmlContent.substring(0, 200) + "..." : htmlContent));
            return false;
        }
    }

    public boolean sendStructuredEmail(String to, String studentName, String subject, String title, String description, LocalDateTime dateTime) {
        String formattedDate = dateTime != null ? dateTime.format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")) : "N/A";
        String content = "<h2>Hello " + studentName + ",</h2>"
                + "<p>You have a new notification:</p>"
                + "<table style='border-collapse: collapse; width: 100%; max-width: 600px;'>"
                + "  <tr><td style='padding: 8px; border: 1px solid #ddd;'><strong>Subject</strong></td><td style='padding: 8px; border: 1px solid #ddd;'>" + subject + "</td></tr>"
                + "  <tr><td style='padding: 8px; border: 1px solid #ddd;'><strong>Notification Title</strong></td><td style='padding: 8px; border: 1px solid #ddd;'>" + title + "</td></tr>"
                + "  <tr><td style='padding: 8px; border: 1px solid #ddd;'><strong>Description</strong></td><td style='padding: 8px; border: 1px solid #ddd;'>" + description + "</td></tr>"
                + "  <tr><td style='padding: 8px; border: 1px solid #ddd;'><strong>Date & Time</strong></td><td style='padding: 8px; border: 1px solid #ddd;'>" + formattedDate + "</td></tr>"
                + "</table>"
                + "<br><p>Regards,<br>Academic Portal Support Team</p>";
        return sendEmail(to, subject, content);
    }

    public boolean sendWelcomeEmail(String to, String name) {
        String subject = "Welcome to Student Performance Portal!";
        String content = "<h2>Hello " + name + ",</h2>"
                + "<p>Your student profile has been registered successfully on our Academic Performance Portal.</p>"
                + "<p>You can now log in using your registered credentials to check grades, track lecture attendance, and view predictions.</p>"
                + "<br><p>Regards,<br>Academic Portal Support Team</p>";
        return sendEmail(to, subject, content);
    }

    public boolean sendPasswordChangeEmail(String to, String name) {
        String subject = "Security Notification: Password Changed";
        String content = "<h2>Hello " + name + ",</h2>"
                + "<p>This is to confirm that the password for your Academic Performance Portal account has been changed successfully.</p>"
                + "<p>If you did not make this change, please contact the portal administrator immediately.</p>"
                + "<br><p>Regards,<br>Academic Portal Security Team</p>";
        return sendEmail(to, subject, content);
    }

    public boolean sendAssignmentAlertEmail(String to, String studentName, String assignmentTitle, double maxMarks) {
        String subject = "New Assignment Added";
        String description = "A new assignment has been uploaded. Max Marks: " + maxMarks;
        return sendStructuredEmail(to, studentName, subject, assignmentTitle, description, LocalDateTime.now());
    }

    public boolean sendQuizAlertEmail(String to, String studentName, String quizTitle, double maxMarks) {
        String subject = "New Quiz Scheduled";
        String description = "A new quiz has been scheduled. Max Marks: " + maxMarks;
        return sendStructuredEmail(to, studentName, subject, quizTitle, description, LocalDateTime.now());
    }

    public boolean sendPredictionAlertEmail(String to, String studentName, String riskRating, double overall) {
        String subject = "Performance Prediction Alert";
        String title = "Prediction: " + riskRating;
        String description = "Your overall prediction composite score is " + String.format("%.1f", overall) + "%. Please check your dashboard for recommendations.";
        return sendStructuredEmail(to, studentName, subject, title, description, LocalDateTime.now());
    }
    
    public boolean sendEventAlertEmail(String to, String studentName, String eventTitle, String eventDescription) {
        String subject = "New Event Scheduled";
        return sendStructuredEmail(to, studentName, subject, eventTitle, eventDescription, LocalDateTime.now());
    }
    
    public boolean sendNotificationAlertEmail(String to, String studentName, String notificationTitle, String notificationMessage) {
        String subject = "New Notification Published";
        return sendStructuredEmail(to, studentName, subject, notificationTitle, notificationMessage, LocalDateTime.now());
    }
    
    public boolean sendAttendanceAlertEmail(String to, String studentName, double percentage) {
        String subject = "Low Attendance Alert";
        String title = "Attendance below 75%";
        String description = "Your current attendance is " + String.format("%.1f", percentage) + "%. Please attend more classes to avoid penalties.";
        return sendStructuredEmail(to, studentName, subject, title, description, LocalDateTime.now());
    }
}
