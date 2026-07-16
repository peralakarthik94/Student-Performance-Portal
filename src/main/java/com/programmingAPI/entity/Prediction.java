package com.programmingAPI.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "prediction")
public class Prediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double marks;

    private double attendance;

    @Column(name = "assignment_marks")
    private double assignmentMarks;

    @Column(name = "quiz_marks")
    private double quizMarks;

    private double overall;

    private String prediction;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private Student student;

    public Prediction() {
    }

    public Prediction(Long id, double marks, double attendance,
                      double assignmentMarks, double quizMarks,
                      double overall, String prediction,
                      Student student) {
        this.id = id;
        this.marks = marks;
        this.attendance = attendance;
        this.assignmentMarks = assignmentMarks;
        this.quizMarks = quizMarks;
        this.overall = overall;
        this.prediction = prediction;
        this.student = student;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        this.marks = marks;
    }

    public double getAttendance() {
        return attendance;
    }

    public void setAttendance(double attendance) {
        this.attendance = attendance;
    }

    public double getAssignmentMarks() {
        return assignmentMarks;
    }

    public void setAssignmentMarks(double assignmentMarks) {
        this.assignmentMarks = assignmentMarks;
    }

    public double getQuizMarks() {
        return quizMarks;
    }

    public void setQuizMarks(double quizMarks) {
        this.quizMarks = quizMarks;
    }

    public double getOverall() {
        return overall;
    }

    public void setOverall(double overall) {
        this.overall = overall;
    }

    public String getPrediction() {
        return prediction;
    }

    public void setPrediction(String prediction) {
        this.prediction = prediction;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }
}