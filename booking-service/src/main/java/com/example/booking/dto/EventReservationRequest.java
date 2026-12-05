package com.example.booking.dto;

public class EventReservationRequest {

    private Integer quantity;

    public EventReservationRequest() {
    }

    public EventReservationRequest(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}