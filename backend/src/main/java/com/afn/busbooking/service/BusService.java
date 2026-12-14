package com.afn.busbooking.service;

import com.afn.busbooking.model.Bus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BusService {

    private final List<Bus> buses = new ArrayList<>();

    public BusService() {

        buses.add(new Bus("BUS001", "Orange Travels",
                "Hyderabad", "Bangalore",
                "21:00", "06:00", 900, 40, 35));

        buses.add(new Bus("BUS002", "VRL Travels",
                "Hyderabad", "Chennai",
                "20:30", "07:00", 850, 40, 30));

        buses.add(new Bus("BUS003", "Morning Star",
                "Hyderabad", "Vijayawada",
                "22:00", "05:00", 600, 40, 32));

        buses.add(new Bus("BUS004", "SRS Travels",
                "Hyderabad", "Visakhapatnam",
                "19:00", "07:00", 1100, 40, 28));

        buses.add(new Bus("BUS005", "Kaveri Travels",
                "Hyderabad", "Ramachandrapuram",
                "20:00", "06:00", 750, 40, 25));
    }

    public List<Bus> getAllBuses() {
        return buses;
    }

    public List<Bus> searchBuses(String destination) {

        return buses.stream()
                .filter(bus -> bus.getDestination()
                        .equalsIgnoreCase(destination))
                .toList();
    }
}