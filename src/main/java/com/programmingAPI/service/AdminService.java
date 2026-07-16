package com.programmingAPI.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.programmingAPI.entity.Admin;
import com.programmingAPI.repository.AdminRepository;


@Service
public class AdminService {


    @Autowired
    private AdminRepository adminRepository;



    public Admin login(String username, String password) {


        Admin admin = adminRepository.findByUsername(username);


        if(admin != null && admin.getPassword().equals(password)) {

            return admin;

        }


        return null;
    }



    public Admin saveAdmin(Admin admin){

        return adminRepository.save(admin);

    }

    public Admin getAdminByUsername(String username) {
        return adminRepository.findByUsername(username);
    }

}