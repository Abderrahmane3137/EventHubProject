package com.example.demo.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.ReservationRequest;
import com.example.demo.entity.Event;
import com.example.demo.service.EventService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public List<Event> listEvents() {
        return eventService.listEvents();
    }

    @GetMapping("/{id}")
    public Event getEvent(@PathVariable("id") Long id) {
        return eventService.getEvent(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Event createEvent(@Valid @RequestBody Event event) {
        return eventService.createEvent(event);
    }

    @PutMapping("/{id}")
    public Event updateEvent(
            @PathVariable("id") Long id,
            @Valid @RequestBody Event event) {
        return eventService.updateEvent(id, event);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEvent(@PathVariable("id") Long id) {
        eventService.deleteEvent(id);
    }

    @PostMapping("/{id}/reservations")
    public Event reserveSeats(
            @PathVariable Long id,
            @Valid @RequestBody ReservationRequest request) {

        return eventService.reserveSeats(id, request.getQuantity());
    }

    @PostMapping("/{id}/seats/release")
    public Event releaseSeats(
            @PathVariable Long id,
            @Valid @RequestBody ReservationRequest request) {

        return eventService.releaseSeats(id, request.getQuantity());
    }
}