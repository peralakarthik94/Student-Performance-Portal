package com.programmingAPI.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.programmingAPI.entity.Quiz;
import com.programmingAPI.repository.QuizRepository;

@Service
public class QuizService {

    @Autowired
    private QuizRepository quizRepository;

    public Quiz saveQuiz(Quiz quiz){
        return quizRepository.save(quiz);
    }

    public List<Quiz> getAllQuiz(){
        return quizRepository.findAll();
    }

    public Quiz getQuizById(Long id){
        return quizRepository.findById(id).get();
    }

    public void deleteQuiz(Long id){
        quizRepository.deleteById(id);
    }

    public List<Quiz> getStudentQuiz(Long studentId){
        return quizRepository.findByStudentId(studentId);
    }

}