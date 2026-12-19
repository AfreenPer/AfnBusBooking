package com.afn.busbooking.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "booked_seats",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_bus_date_seat",
        columnNames = {"bus_id", "journey_date", "seat_number"}
    )
)
public class BookedSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "bus_id")
    private Bus bus;

    @ManyToOne(optional = false)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    private LocalDate journeyDate;
    private int seatNumber;

    public BookedSeat() {}

    public BookedSeat(Bus bus, Booking booking,
                      LocalDate journeyDate, int seatNumber) {
        this.bus = bus;
        this.booking = booking;
        this.journeyDate = journeyDate;
        this.seatNumber = seatNumber;
    }

    public Booking getBooking() { return booking; }
    public int getSeatNumber() { return seatNumber; }
}
