package com.example.demo.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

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

        int bookedSeats = event.getCapacity() - event.getAvailableSeats();

        if (updatedEvent.getCapacity() < bookedSeats) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La capacité ne peut pas être inférieure au nombre de places réservées"
            );
        }

        event.setName(updatedEvent.getName());
        event.setLocation(updatedEvent.getLocation());
        event.setPrice(updatedEvent.getPrice());
        event.setCapacity(updatedEvent.getCapacity());

        event.setAvailableSeats(updatedEvent.getCapacity() - bookedSeats);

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

    @Transactional
    public Event reserveSeats(Long id, Integer quantity) {

        findEvent(id);

        int updatedRows = eventRepository.reserveSeats(id, quantity);

        if (updatedRows == 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Pas assez de places disponibles"
            );
        }

        return findEvent(id);
    }

    @Transactional
    public Event releaseSeats(Long id, Integer quantity) {

        findEvent(id);

        int updatedRows = eventRepository.releaseSeats(id, quantity);

        if (updatedRows == 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Impossible de restituer les places"
            );
        }

        return findEvent(id);
    }
}