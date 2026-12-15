package com.example.booking;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class BookingEventPublisher {

    private final StringRedisTemplate redisTemplate;

    public BookingEventPublisher(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void publish(String eventType, Long bookingId, Long eventId, int quantity) {
        String message = String.format(
                "{\"eventType\":\"%s\",\"bookingId\":%d,\"eventId\":%d,\"quantity\":%d}",
                eventType, bookingId, eventId, quantity
        );
        redisTemplate.convertAndSend("booking-events", message);
    }
}