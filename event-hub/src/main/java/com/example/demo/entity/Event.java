package com.example.demo.entity;

public class Event {
    private Long id;
    private String name;
    private String location;
    private double price;
    private int capacity;
    private int availableSeats;

    public Event() {}

    public Event(Long id, String name, String location,
                 double price, int capacity, int availableSeats) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.price = price;
        this.capacity = capacity;
        this.availableSeats = availableSeats;
    }

    public Long getId() { 
        return id; 
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public double getPrice() {
        return price;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }
}
