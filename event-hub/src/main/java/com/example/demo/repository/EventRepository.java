package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.Event;

public interface EventRepository extends JpaRepository<Event, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE Event e
        SET e.availableSeats = e.availableSeats - :quantity
        WHERE e.id = :id
        AND e.availableSeats >= :quantity
        """)
    int reserveSeats(
        @Param("id") Long id,
        @Param("quantity") Integer quantity
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE Event e
        SET e.availableSeats = e.availableSeats + :quantity
        WHERE e.id = :id
        AND e.availableSeats + :quantity <= e.capacity
        """)
    int releaseSeats(
        @Param("id") Long id,
        @Param("quantity") Integer quantity
    );
}