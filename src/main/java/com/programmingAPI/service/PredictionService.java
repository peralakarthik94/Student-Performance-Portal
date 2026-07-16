package com.programmingAPI.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.programmingAPI.entity.Prediction;
import com.programmingAPI.repository.PredictionRepository;

@Service
public class PredictionService {

    @Autowired
    private PredictionRepository predictionRepository;

    public Prediction savePrediction(Prediction prediction) {
        return predictionRepository.save(prediction);
    }

    public List<Prediction> getAllPredictions() {
        return predictionRepository.findAll();
    }

    public Prediction getPredictionById(Long id) {
        return predictionRepository.findById(id).get();
    }

    public void deletePrediction(Long id) {
        predictionRepository.deleteById(id);
    }

    public List<Prediction> getStudentPredictions(Long studentId) {
        return predictionRepository.findByStudentId(studentId);
    }

}