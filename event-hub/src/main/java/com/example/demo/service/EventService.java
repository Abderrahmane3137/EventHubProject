package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.example.demo.entity.Event;

@Service
public class EventService {

    private final List<Event> events = new ArrayList<>();
    private Long nextId = 3L;

    public EventService() {
        events.add(new Event(
            1L, "Concert étudiant", "Paris",
            25.0, 100, 100
        ));

        events.add(new Event(
            2L, "Conférence informatique", "Paris",
            10.0, 50, 50
        ));
    }

    public List<Event> listEvents() {
        return events;
    }

    public Event getEvent(Long id) {
        return findEvent(id);
    }

    public Event createEvent(Event event) {
        Event newEvent = new Event(
            nextId++,
            event.getName(),
            event.getLocation(),
            event.getPrice(),
            event.getCapacity(),
            event.getCapacity()
        );

        events.add(newEvent);
        return newEvent;
    }

    public Event updateEvent(Long id, Event updatedEvent) {
        Event event = findEvent(id);

        event.setName(updatedEvent.getName());
        event.setLocation(updatedEvent.getLocation());
        event.setPrice(updatedEvent.getPrice());
        event.setCapacity(updatedEvent.getCapacity());
        event.setAvailableSeats(updatedEvent.getAvailableSeats());

        return event;
    }

    public void deleteEvent(Long id) {
        events.remove(findEvent(id));
    }

    private Event findEvent(Long id) {
        return events.stream()
            .filter(event -> event.getId().equals(id))
            .findFirst()
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Event not found"
            ));
    }
}