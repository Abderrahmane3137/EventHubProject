package com.example.booking.service;

import com.example.booking.BookingEventPublisher;
import com.example.booking.dto.EventReservationRequest;
import com.example.booking.entity.Booking;
import com.example.booking.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import org.springframework.http.HttpStatus;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RestClient eventRestClient;
    private final BookingEventPublisher eventPublisher;

    public BookingService(
            BookingRepository bookingRepository,
            RestClient eventRestClient,
            BookingEventPublisher eventPublisher) {
        this.bookingRepository = bookingRepository;
        this.eventRestClient = eventRestClient;
        this.eventPublisher = eventPublisher;
    }

    public Booking createBooking(Long eventId, Integer quantity) {

        try {
            // 1. Réserver les places auprès d'Event Service
            eventRestClient.post()
                    .uri("/events/{id}/reservations", eventId)
                    .body(new EventReservationRequest(quantity))
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException e) {

            // 2. Renvoyer le même code HTTP que celui d'Event Service
            throw new ResponseStatusException(
                    HttpStatusCode.valueOf(e.getStatusCode().value()),
                    "Impossible de réserver les places"
            );
        }

        // 3. Enregistrer la réservation uniquement si l'étape 1 réussit
        Booking booking = new Booking(
                eventId,
                quantity,
                "PENDING_PAYMENT"
        );

        Booking savedBooking = bookingRepository.save(booking);

        // 4. Publier l'événement BookingCreated dans Redis
        eventPublisher.publish(
                "BookingCreated",
                savedBooking.getId(),
                savedBooking.getEventId(),
                savedBooking.getQuantity()
        );

        return savedBooking;
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Réservation introuvable"
                ));
    }

    public Booking cancelBooking(Long id) {

        // 1. Vérifier que la réservation existe
        Booking booking = getBookingById(id);

        // 2. Empêcher une deuxième annulation
        if ("CANCELLED".equals(booking.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cette réservation est déjà annulée"
            );
        }

        try {
            // 3. Restituer les places auprès d'Event Service
            eventRestClient.post()
                    .uri("/events/{id}/seats/release", booking.getEventId())
                    .body(new EventReservationRequest(booking.getQuantity()))
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientResponseException e) {
            throw new ResponseStatusException(
                    HttpStatusCode.valueOf(e.getStatusCode().value()),
                    "Impossible de restituer les places"
            );
        }

        // 4. Mettre à jour le statut
        booking.setStatus("CANCELLED");
        Booking updatedBooking = bookingRepository.save(booking);

        // 5. Publier l'événement BookingCancelled dans Redis
        eventPublisher.publish(
                "BookingCancelled",
                updatedBooking.getId(),
                updatedBooking.getEventId(),
                updatedBooking.getQuantity()
        );

        return updatedBooking;
    }
}