package com.programmingAPI.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.programmingAPI.entity.UpcomingEvent;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface UpcomingEventRepository extends JpaRepository<UpcomingEvent, Long> {

    List<UpcomingEvent> findByEventDateAfterOrderByEventDateAsc(LocalDate date);

    List<UpcomingEvent> findAllByOrderByEventDateDesc();
}
