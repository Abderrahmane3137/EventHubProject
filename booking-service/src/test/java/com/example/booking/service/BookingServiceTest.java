
package com.example.booking.service;

import com.example.booking.entity.Booking;
import com.example.booking.repository.BookingRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient.RequestBodyUriSpec;
import org.springframework.web.client.RestClient.RequestBodySpec;
import org.springframework.web.client.RestClient.ResponseSpec;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private RestClient eventRestClient;

    @InjectMocks
    private BookingService bookingService;

    private Booking booking;

    @BeforeEach
    void setUp() {
        booking = new Booking(1L, 2, "PENDING_PAYMENT");
        booking.setId(1L);
    }

    @Test
    void getBookingByIdShouldReturnBooking() {
        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));

        Booking result = bookingService.getBookingById(1L);

        assertEquals(1L, result.getEventId());
        assertEquals(2, result.getQuantity());
        assertEquals("PENDING_PAYMENT", result.getStatus());
    }

    @Test
    void getBookingByIdShouldThrowWhenNotFound() {
        when(bookingRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> bookingService.getBookingById(999L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void cancelBookingShouldRejectAlreadyCancelledBooking() {
        booking.setStatus("CANCELLED");

        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> bookingService.cancelBooking(1L)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void createBookingShouldSaveBookingWhenEventServiceSucceeds() {
        RestClient.RequestBodyUriSpec requestBodyUriSpec = mock(RestClient.RequestBodyUriSpec.class);
        RestClient.RequestBodySpec requestBodySpec = mock(RestClient.RequestBodySpec.class);
        RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);

        when(eventRestClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/events/{id}/reservations", 1L))
                .thenReturn(requestBodySpec);
        doReturn(requestBodySpec)
                .when(requestBodySpec)
                .body(any(Object.class));
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.toBodilessEntity()).thenReturn(ResponseEntity.ok().build());

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Booking result = bookingService.createBooking(1L, 2);

        assertEquals(1L, result.getEventId());
        assertEquals(2, result.getQuantity());
        assertEquals("PENDING_PAYMENT", result.getStatus());

        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void createBookingShouldNotSaveWhenEventServiceFails() {
        RestClient.RequestBodyUriSpec requestBodyUriSpec =
                mock(RestClient.RequestBodyUriSpec.class);
        RestClient.RequestBodySpec requestBodySpec =
                mock(RestClient.RequestBodySpec.class);
        RestClient.ResponseSpec responseSpec =
                mock(RestClient.ResponseSpec.class);

        when(eventRestClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/events/{id}/reservations", 1L))
                .thenReturn(requestBodySpec);
        doReturn(requestBodySpec)
                .when(requestBodySpec)
                .body(any(Object.class));
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);

        when(responseSpec.toBodilessEntity()).thenThrow(
                new RestClientResponseException(
                        "Pas assez de places disponibles",
                        400,
                        "Bad Request",
                        null,
                        null,
                        null
                )
        );

        assertThrows(
                ResponseStatusException.class,
                () -> bookingService.createBooking(1L, 2)
        );

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void cancelBookingShouldReleaseSeatsAndSaveCancelledStatus() {
        RestClient.RequestBodyUriSpec requestBodyUriSpec =
                mock(RestClient.RequestBodyUriSpec.class);
        RestClient.RequestBodySpec requestBodySpec =
                mock(RestClient.RequestBodySpec.class);
        RestClient.ResponseSpec responseSpec =
                mock(RestClient.ResponseSpec.class);

        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));

        when(eventRestClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/events/{id}/seats/release", 1L))
                .thenReturn(requestBodySpec);

        doReturn(requestBodySpec)
                .when(requestBodySpec)
                .body(any(Object.class));

        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.toBodilessEntity())
                .thenReturn(ResponseEntity.ok().build());

        when(bookingRepository.save(booking)).thenReturn(booking);

        Booking result = bookingService.cancelBooking(1L);

        assertEquals("CANCELLED", result.getStatus());

        verify(eventRestClient).post();
        verify(bookingRepository).save(booking);
    }

    @Test
    void cancelBookingShouldNotSaveWhenEventServiceFails() {
        RestClient.RequestBodyUriSpec requestBodyUriSpec =
                mock(RestClient.RequestBodyUriSpec.class);
        RestClient.RequestBodySpec requestBodySpec =
                mock(RestClient.RequestBodySpec.class);
        RestClient.ResponseSpec responseSpec =
                mock(RestClient.ResponseSpec.class);

        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));

        when(eventRestClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/events/{id}/seats/release", 1L))
                .thenReturn(requestBodySpec);

        doReturn(requestBodySpec)
                .when(requestBodySpec)
                .body(any(Object.class));

        when(requestBodySpec.retrieve()).thenReturn(responseSpec);

        when(responseSpec.toBodilessEntity()).thenThrow(
                new RestClientResponseException(
                        "Impossible de restituer les places",
                        400,
                        "Bad Request",
                        null,
                        null,
                        null
                )
        );

        assertThrows(
                ResponseStatusException.class,
                () -> bookingService.cancelBooking(1L)
        );

        assertEquals("PENDING_PAYMENT", booking.getStatus());

        verify(bookingRepository, never()).save(any(Booking.class));
    }
}
