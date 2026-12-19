package com.afn.busbooking.service;

import com.afn.busbooking.dto.*;
import com.afn.busbooking.model.*;
import com.afn.busbooking.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    private final BusService busService;
    private final BookingRepository bookingRepository;
    private final PassengerRepository passengerRepository;
    private final BookedSeatRepository bookedSeatRepository;

    public BookingService(
            BusService busService,
            BookingRepository bookingRepository,
            PassengerRepository passengerRepository,
            BookedSeatRepository bookedSeatRepository) {

        this.busService = busService;
        this.bookingRepository = bookingRepository;
        this.passengerRepository = passengerRepository;
        this.bookedSeatRepository = bookedSeatRepository;
    }

    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request) {

        if (request.busId() == null || request.journeyDate() == null) {
            throw new IllegalArgumentException("Bus and journey date are required");
        }

        if (request.journeyDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Journey date cannot be in the past");
        }

        List<PassengerRequest> passengers = request.passengers();

        if (passengers == null || passengers.isEmpty() || passengers.size() > 6) {
            throw new IllegalArgumentException("Select between 1 and 6 passengers");
        }

        Bus bus = busService.getBus(request.busId());

        List<Integer> seats = passengers.stream()
                .map(PassengerRequest::seatNumber)
                .toList();

        if (seats.stream().distinct().count() != seats.size()) {
            throw new IllegalArgumentException("Duplicate seats in this booking");
        }

        for (PassengerRequest p : passengers) {

            if (p.name() == null || p.name().isBlank()) {
                throw new IllegalArgumentException("Passenger name is required");
            }

            if (p.age() < 1 || p.age() > 100) {
                throw new IllegalArgumentException("Invalid passenger age");
            }

            if (p.seatNumber() < 1 || p.seatNumber() > bus.getTotalSeats()) {
                throw new IllegalArgumentException("Invalid seat number");
            }

            if (p.gender() == null ||
                !List.of("Male", "Female", "Other").contains(p.gender())) {
                throw new IllegalArgumentException("Invalid passenger gender");
            }

            if (bookedSeatRepository
                    .existsByBus_BusIdAndJourneyDateAndSeatNumber(
                        bus.getBusId(), request.journeyDate(), p.seatNumber())) {
                throw new IllegalStateException(
                    "Seat S" + p.seatNumber() + " is already booked");
            }
        }

        BigDecimal totalFare = BigDecimal.valueOf(bus.getFare())
                .multiply(BigDecimal.valueOf(passengers.size()));

        String bookingCode = "AFN-" +
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Booking booking = bookingRepository.save(
                new Booking(bookingCode, bus, request.journeyDate(), totalFare));

        for (PassengerRequest p : passengers) {

            passengerRepository.save(new Passenger(
                booking, p.name(), p.age(), p.gender(), p.seatNumber()));

            bookedSeatRepository.save(new BookedSeat(
                bus, booking, request.journeyDate(), p.seatNumber()));
        }

        return new BookingResponse(
            bookingCode,
            bus.getBusName(),
            bus.getSource(),
            bus.getDestination(),
            request.journeyDate(),
            seats,
            totalFare,
            "CONFIRMED"
        );
    }

    public BookingResponse getBooking(String bookingCode) {

        Booking booking = bookingRepository.findByBookingCode(bookingCode)
                .orElseThrow(() ->
                    new IllegalArgumentException("Booking not found"));

        List<Integer> seats = bookedSeatRepository
                .findByBooking_Id(booking.getId())
                .stream()
                .map(BookedSeat::getSeatNumber)
                .toList();

        return new BookingResponse(
            booking.getBookingCode(),
            booking.getBus().getBusName(),
            booking.getBus().getSource(),
            booking.getBus().getDestination(),
            booking.getJourneyDate(),
            seats,
            booking.getTotalFare(),
            booking.getStatus()
        );
    }
}
