package com.afn.busbooking.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String bookingCode;

    @ManyToOne(optional = false)
    @JoinColumn(name = "bus_id")
    private Bus bus;

    private LocalDate journeyDate;
    private BigDecimal totalFare;
    private String status;
    private LocalDateTime createdAt;

    public Booking() {}

    public Booking(String bookingCode, Bus bus,
                   LocalDate journeyDate, BigDecimal totalFare) {
        this.bookingCode = bookingCode;
        this.bus = bus;
        this.journeyDate = journeyDate;
        this.totalFare = totalFare;
        this.status = "CONFIRMED";
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getBookingCode() { return bookingCode; }
    public Bus getBus() { return bus; }
    public LocalDate getJourneyDate() { return journeyDate; }
    public BigDecimal getTotalFare() { return totalFare; }
    public String getStatus() { return status; }
}
