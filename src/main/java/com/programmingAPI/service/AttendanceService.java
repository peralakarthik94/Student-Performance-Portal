package com.programmingAPI.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.programmingAPI.entity.Attendance;
import com.programmingAPI.repository.AttendanceRepository;


@Service
public class AttendanceService {


    @Autowired
    private AttendanceRepository attendanceRepository;



    public Attendance saveAttendance(Attendance attendance){

        return attendanceRepository.save(attendance);

    }



    public List<Attendance> getAllAttendance(){

        return attendanceRepository.findAll();

    }



    public Attendance getAttendanceById(Long id){

        return attendanceRepository.findById(id).get();

    }



    public void deleteAttendance(Long id){

        attendanceRepository.deleteById(id);

    }



    public List<Attendance> getStudentAttendance(Long studentId){

        return attendanceRepository.findByStudentId(studentId);

    }

}