package com.example.demo.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.entity.Event;
import com.example.demo.repository.EventRepository;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public List<Event> listEvents() {
        return eventRepository.findAll();
    }

    public Event getEvent(Long id) {
        return findEvent(id);
    }

    public Event createEvent(Event event) {
        event.setId(null);
        event.setAvailableSeats(event.getCapacity());
        return eventRepository.save(event);
    }

    public Event updateEvent(Long id, Event updatedEvent) {
        Event event = findEvent(id);

        event.setName(updatedEvent.getName());
        event.setLocation(updatedEvent.getLocation());
        event.setPrice(updatedEvent.getPrice());
        event.setCapacity(updatedEvent.getCapacity());
        event.setAvailableSeats(updatedEvent.getAvailableSeats());

        return eventRepository.save(event);
    }

    public void deleteEvent(Long id) {
        Event event = findEvent(id);
        eventRepository.delete(event);
    }

    private Event findEvent(Long id) {
        return eventRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Event not found"));
    }
}