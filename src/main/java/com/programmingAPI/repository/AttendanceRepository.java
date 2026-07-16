package com.programmingAPI.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.programmingAPI.entity.Attendance;


public interface AttendanceRepository 
        extends JpaRepository<Attendance, Long> {


    List<Attendance> findByStudentId(Long studentId);

}