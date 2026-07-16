package com.programmingAPI.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.programmingAPI.entity.Notification;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    @Query("SELECT n FROM Notification n WHERE n.visibleTo = 'ALL' OR n.visibleTo = :email OR n.visibleTo = :department ORDER BY n.createdAt DESC")
    List<Notification> findVisibleNotifications(@Param("email") String email, @Param("department") String department);

    List<Notification> findAllByOrderByCreatedAtDesc();
}
