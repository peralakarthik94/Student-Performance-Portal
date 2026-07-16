package com.programmingAPI.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "notification_read_status", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"student_id", "notification_id"})
})
public class NotificationReadStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private Student student;

    @ManyToOne
    @JoinColumn(name = "notification_id")
    private Notification notification;

    public NotificationReadStatus() {
    }

    public NotificationReadStatus(Student student, Notification notification) {
        this.student = student;
        this.notification = notification;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Notification getNotification() {
        return notification;
    }

    public void setNotification(Notification notification) {
        this.notification = notification;
    }
}
