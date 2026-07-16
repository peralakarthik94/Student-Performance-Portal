package com.programmingAPI.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.programmingAPI.entity.Quiz;

public interface QuizRepository extends JpaRepository<Quiz, Long>{

    List<Quiz> findByStudentId(Long studentId);

}