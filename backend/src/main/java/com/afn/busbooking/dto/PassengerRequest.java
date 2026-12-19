package com.afn.busbooking.dto;

public record PassengerRequest(
    String name,
    int age,
    String gender,
    int seatNumber
) {}
