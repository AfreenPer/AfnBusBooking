package com.afn.busbooking.dto;

public record BusSearchResponse(
        String busId,
        String busName,
        String source,
        String destination,
        String departureTime,
        String arrivalTime,
        double fare,
        int totalSeats,
        int availableSeats
) {}
