package com.programmingAPI.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.programmingAPI.entity.Marks;
import com.programmingAPI.repository.MarksRepository;

@Service
public class MarksService {

    @Autowired
    private MarksRepository marksRepository;

    // Save Marks
    public Marks saveMarks(Marks marks) {
        return marksRepository.save(marks);
    }

    // View All Marks
    public List<Marks> getAllMarks() {
        return marksRepository.findAll();
    }

    // Get Marks by ID
    public Optional<Marks> getMarksById(Long id) {
        return marksRepository.findById(id);
    }

    // Delete Marks
    public void deleteMarks(Long id) {
        marksRepository.deleteById(id);
    }

    // Get All Marks of a Particular Student
    public List<Marks> getMarksByStudentId(Long studentId) {
        return marksRepository.findByStudentId(studentId);
    }

    // Update Marks
    public Marks updateMarks(Marks marks) {
        return marksRepository.save(marks);
    }
}