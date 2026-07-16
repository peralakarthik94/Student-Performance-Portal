package com.programmingAPI.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.programmingAPI.entity.Admin;

public interface AdminRepository extends JpaRepository<Admin, Long> {

    Admin findByUsername(String username);

}