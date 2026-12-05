
package com.example.demo;

import com.example.demo.entity.Event;
import com.example.demo.repository.EventRepository;
import com.example.demo.service.EventService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private EventService eventService;

    private Event event;

    @BeforeEach
    void setUp() {
        event = new Event();
        event.setId(1L);
        event.setName("Concert étudiant");
        event.setLocation("Paris");
        event.setPrice(20.0);
        event.setCapacity(50);
        event.setAvailableSeats(40);
    }

    @Test
    void updateEventShouldPreserveBookedSeats() {
        Event updatedEvent = new Event();
        updatedEvent.setName("Concert 2027");
        updatedEvent.setLocation("Marseille");
        updatedEvent.setPrice(25.0);
        updatedEvent.setCapacity(60);

        when(eventRepository.findById(1L))
                .thenReturn(Optional.of(event));

        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Event result = eventService.updateEvent(1L, updatedEvent);

        assertEquals(60, result.getCapacity());
        assertEquals(50, result.getAvailableSeats());
        assertEquals("Concert 2027", result.getName());

        verify(eventRepository).save(event);
    }

    @Test
    void updateEventShouldRejectCapacityBelowBookedSeats() {
        Event updatedEvent = new Event();
        updatedEvent.setName("Concert 2027");
        updatedEvent.setLocation("Marseille");
        updatedEvent.setPrice(25.0);
        updatedEvent.setCapacity(5);

        when(eventRepository.findById(1L))
                .thenReturn(Optional.of(event));

        assertThrows(
                ResponseStatusException.class,
                () -> eventService.updateEvent(1L, updatedEvent)
        );

        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void reserveSeatsShouldDecreaseAvailableSeats() {
        when(eventRepository.findById(1L))
                .thenReturn(Optional.of(event));

        when(eventRepository.reserveSeats(1L, 5))
                .thenAnswer(invocation -> {
                    event.setAvailableSeats(35);
                    return 1;
                });

        Event result = eventService.reserveSeats(1L, 5);

        assertEquals(35, result.getAvailableSeats());
        verify(eventRepository).reserveSeats(1L, 5);
    }

    @Test
    void reserveSeatsShouldRejectInsufficientSeats() {
        when(eventRepository.findById(1L))
                .thenReturn(Optional.of(event));

        when(eventRepository.reserveSeats(1L, 50))
                .thenReturn(0);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> eventService.reserveSeats(1L, 50)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void releaseSeatsShouldIncreaseAvailableSeats() {
        when(eventRepository.findById(1L))
                .thenReturn(Optional.of(event));

        when(eventRepository.releaseSeats(1L, 5))
                .thenAnswer(invocation -> {
                    event.setAvailableSeats(45);
                    return 1;
                });

        Event result = eventService.releaseSeats(1L, 5);

        assertEquals(45, result.getAvailableSeats());
        verify(eventRepository).releaseSeats(1L, 5);
    }

    @Test
    void releaseSeatsShouldRejectExceedingCapacity() {
        when(eventRepository.findById(1L))
                .thenReturn(Optional.of(event));

        when(eventRepository.releaseSeats(1L, 15))
                .thenReturn(0);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> eventService.releaseSeats(1L, 15)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(eventRepository).releaseSeats(1L, 15);
    }
}
