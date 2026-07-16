package com.programmingAPI.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.programmingAPI.entity.NotificationReadStatus;
import java.util.List;

@Repository
public interface NotificationReadStatusRepository extends JpaRepository<NotificationReadStatus, Long> {

    List<NotificationReadStatus> findByStudentId(Long studentId);

    boolean existsByStudentIdAndNotificationId(Long studentId, Long notificationId);
}
