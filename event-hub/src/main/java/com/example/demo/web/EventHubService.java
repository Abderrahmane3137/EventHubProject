package com.example.demo.web;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.entity.Event;

@RestController
@RequestMapping("/events")
public class EventHubService {
     private final List<Event> events = new ArrayList<>();

    public EventHubService() {
        events.add(new Event(
            1L, "Concert étudiant", "Paris",
            25.0, 100, 100
        ));

        events.add(new Event(
            2L, "Conférence informatique", "Paris",
            10.0, 50, 50
        ));
    }

    @GetMapping
    public List<Event> listEvents() {
        return events;
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Event getEvent(@PathVariable("id") Long id) {
        return events.stream()
                .filter(event -> event.getId().equals(id))
                .findFirst()
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"
                    )
                );
    }
}
