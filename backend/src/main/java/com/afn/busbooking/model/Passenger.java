package com.afn.busbooking.model;

import jakarta.persistence.*;

@Entity
@Table(name = "passengers")
public class Passenger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    private String name;
    private int age;
    private String gender;
    private int seatNumber;

    public Passenger() {}

    public Passenger(Booking booking, String name,
                     int age, String gender, int seatNumber) {
        this.booking = booking;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.seatNumber = seatNumber;
    }
}
