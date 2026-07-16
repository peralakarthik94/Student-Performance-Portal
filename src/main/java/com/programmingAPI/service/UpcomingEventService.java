package com.programmingAPI.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.programmingAPI.entity.UpcomingEvent;
import com.programmingAPI.repository.UpcomingEventRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class UpcomingEventService {

    @Autowired
    private UpcomingEventRepository upcomingEventRepository;

    public void saveEvent(UpcomingEvent event) {
        upcomingEventRepository.save(event);
    }

    public List<UpcomingEvent> getFutureEvents() {
        // Display events that occur today or in the future
        return upcomingEventRepository.findByEventDateAfterOrderByEventDateAsc(LocalDate.now().minusDays(1));
    }

    public List<UpcomingEvent> getAllEvents() {
        return upcomingEventRepository.findAllByOrderByEventDateDesc();
    }

    public Optional<UpcomingEvent> getEventById(Long id) {
        return upcomingEventRepository.findById(id);
    }

    public void deleteEvent(Long id) {
        upcomingEventRepository.deleteById(id);
    }
}
