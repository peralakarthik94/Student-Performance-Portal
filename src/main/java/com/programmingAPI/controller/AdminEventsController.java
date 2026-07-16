package com.programmingAPI.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.programmingAPI.entity.UpcomingEvent;
import com.programmingAPI.service.UpcomingEventService;
import com.programmingAPI.service.ActivityLogService;

import java.util.Optional;

@Controller
@RequestMapping("/admin/events")
public class AdminEventsController {

    @Autowired
    private UpcomingEventService upcomingEventService;

    @Autowired
    private ActivityLogService activityLogService;

    @GetMapping
    public String viewEvents(Model model) {
        model.addAttribute("events", upcomingEventService.getAllEvents());
        return "admin-events";
    }

    @GetMapping("/add")
    public String addEventPage(Model model) {
        model.addAttribute("event", new UpcomingEvent());
        return "add-event";
    }

    @PostMapping("/save")
    public String saveEvent(@ModelAttribute UpcomingEvent event) {
        boolean isNew = event.getId() == null;
        upcomingEventService.saveEvent(event);

        if (isNew) {
            activityLogService.logActivity("ADMIN", "Created Upcoming Event: " + event.getTitle());
        } else {
            activityLogService.logActivity("ADMIN", "Updated Upcoming Event: " + event.getTitle());
        }

        return "redirect:/admin/events";
    }

    @GetMapping("/edit/{id}")
    public String editEventPage(@PathVariable Long id, Model model) {
        Optional<UpcomingEvent> event = upcomingEventService.getEventById(id);
        if (event.isPresent()) {
            model.addAttribute("event", event.get());
            return "add-event";
        }
        return "redirect:/admin/events";
    }

    @GetMapping("/delete/{id}")
    public String deleteEvent(@PathVariable Long id) {
        Optional<UpcomingEvent> eventOpt = upcomingEventService.getEventById(id);
        upcomingEventService.deleteEvent(id);
        eventOpt.ifPresent(event -> activityLogService.logActivity("ADMIN", "Deleted Upcoming Event: " + event.getTitle()));
        return "redirect:/admin/events";
    }
}
