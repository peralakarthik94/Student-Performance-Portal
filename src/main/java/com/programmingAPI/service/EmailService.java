package com.programmingAPI.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    public void sendEmail(String to, String subject, String htmlContent) {
        if (mailSender == null) {
            System.err.println("✉️ [EMAIL SERVICE] JavaMailSender is not configured. Email to " + to + " was skipped.");
            System.out.println("Subject: " + subject);
            System.out.println("Content: " + htmlContent);
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            System.out.println("✉️ [EMAIL SERVICE] Email sent successfully to: " + to);
        } catch (Exception e) {
            System.err.println("⚠️ [EMAIL SERVICE] Failed to send email to " + to + ": " + e.getMessage());
            System.out.println("Fallback Subject: " + subject);
            System.out.println("Fallback Content preview: " + (htmlContent.length() > 200 ? htmlContent.substring(0, 200) + "..." : htmlContent));
        }
    }

    public void sendWelcomeEmail(String to, String name) {
        String subject = "Welcome to Student Performance Portal!";
        String content = "<h2>Hello " + name + ",</h2>"
                + "<p>Your student profile has been registered successfully on our Academic Performance Portal.</p>"
                + "<p>You can now log in using your registered credentials to check grades, track lecture attendance, and view predictions.</p>"
                + "<br><p>Regards,<br>Academic Portal Support Team</p>";
        sendEmail(to, subject, content);
    }

    public void sendPasswordChangeEmail(String to, String name) {
        String subject = "Security Notification: Password Changed";
        String content = "<h2>Hello " + name + ",</h2>"
                + "<p>This is to confirm that the password for your Academic Performance Portal account has been changed successfully.</p>"
                + "<p>If you did not make this change, please contact the portal administrator immediately.</p>"
                + "<br><p>Regards,<br>Academic Portal Security Team</p>";
        sendEmail(to, subject, content);
    }

    public void sendAssignmentAlertEmail(String to, String studentName, String assignmentTitle, double maxMarks) {
        String subject = "New Assignment Added Alert";
        String content = "<h2>Hello " + studentName + ",</h2>"
                + "<p>A new assignment has been uploaded to your profile by the administrator:</p>"
                + "<ul>"
                + "  <li><strong>Title:</strong> " + assignmentTitle + "</li>"
                + "  <li><strong>Max Marks:</strong> " + maxMarks + "</li>"
                + "</ul>"
                + "<p>Please visit the portal to complete and submit the details on time.</p>"
                + "<br><p>Regards,<br>Academic Affairs Support Team</p>";
        sendEmail(to, subject, content);
    }

    public void sendQuizAlertEmail(String to, String studentName, String quizTitle, double maxMarks) {
        String subject = "New Quiz Scheduled Alert";
        String content = "<h2>Hello " + studentName + ",</h2>"
                + "<p>A new quiz has been scheduled and recorded under your academic profile:</p>"
                + "<ul>"
                + "  <li><strong>Title:</strong> " + quizTitle + "</li>"
                + "  <li><strong>Max Marks:</strong> " + maxMarks + "</li>"
                + "</ul>"
                + "<p>Please visit the dashboard to review your marks.</p>"
                + "<br><p>Regards,<br>Academic Assessment Team</p>";
        sendEmail(to, subject, content);
    }

    public void sendPredictionAlertEmail(String to, String studentName, String riskRating, double overall) {
        String subject = "New Academic Risk Prediction Available";
        String content = "<h2>Hello " + studentName + ",</h2>"
                + "<p>A new performance prediction rating has been calculated for your profile based on cumulative factors:</p>"
                + "<ul>"
                + "  <li><strong>Risk Category Rating:</strong> " + riskRating + "</li>"
                + "  <li><strong>Composite Score:</strong> " + String.format("%.1f", overall) + "%</li>"
                + "</ul>"
                + "<p>Log in to view complete recommendations and custom tutoring advice on your dashboard prediction gauge.</p>"
                + "<br><p>Regards,<br>Academic Advising System</p>";
        sendEmail(to, subject, content);
    }
}
