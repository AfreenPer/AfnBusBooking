package com.afn.busbooking.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record BookingResponse(
    String bookingId,
    String busName,
    String source,
    String destination,
    LocalDate journeyDate,
    List<Integer> seats,
    BigDecimal totalFare,
    String status
) {}
