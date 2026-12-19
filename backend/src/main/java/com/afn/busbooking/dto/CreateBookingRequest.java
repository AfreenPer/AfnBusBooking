package com.afn.busbooking.dto;

import java.time.LocalDate;
import java.util.List;

public record CreateBookingRequest(
    String busId,
    LocalDate journeyDate,
    List<PassengerRequest> passengers
) {}
