package com.programmingAPI.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.programmingAPI.entity.Notification;
import com.programmingAPI.entity.NotificationReadStatus;
import com.programmingAPI.entity.Student;
import com.programmingAPI.repository.NotificationRepository;
import com.programmingAPI.repository.NotificationReadStatusRepository;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private NotificationReadStatusRepository notificationReadStatusRepository;

    public void addNotification(String title, String message, String visibleTo, Student student) {
        Notification notification = new Notification(title, message, visibleTo, student);
        notificationRepository.save(notification);
    }

    public void addNotification(String message, Student student) {
        // Keep existing signature for backward compatibility
        Notification notification = new Notification("Alert", message, student.getEmail(), student);
        notificationRepository.save(notification);
    }

    public List<Notification> getVisibleNotifications(Student student) {
        return notificationRepository.findVisibleNotifications(student.getEmail(), student.getDepartment());
    }

    public long getUnreadNotificationCount(Student student) {
        List<Notification> visible = getVisibleNotifications(student);
        return visible.stream()
                .filter(n -> !notificationReadStatusRepository.existsByStudentIdAndNotificationId(student.getId(), n.getId()))
                .count();
    }

    public boolean isRead(Student student, Notification notification) {
        return notificationReadStatusRepository.existsByStudentIdAndNotificationId(student.getId(), notification.getId());
    }

    public void markAsRead(Student student, Notification notification) {
        if (!notificationReadStatusRepository.existsByStudentIdAndNotificationId(student.getId(), notification.getId())) {
            NotificationReadStatus status = new NotificationReadStatus(student, notification);
            notificationReadStatusRepository.save(status);
        }
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAllByOrderByCreatedAtDesc();
    }

    public void deleteNotification(Long id) {
        notificationRepository.deleteById(id);
    }

    public Notification getNotificationById(Long id) {
        return notificationRepository.findById(id).orElse(null);
    }
}
