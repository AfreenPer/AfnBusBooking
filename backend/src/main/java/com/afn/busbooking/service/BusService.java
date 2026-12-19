package com.afn.busbooking.service;

import com.afn.busbooking.model.Bus;
import com.afn.busbooking.repository.BusRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BusService implements CommandLineRunner {

    private final BusRepository busRepository;

    public BusService(BusRepository busRepository) {
        this.busRepository = busRepository;
    }

    @Override
    public void run(String... args) {

        if (busRepository.count() == 0) {

            busRepository.saveAll(List.of(
                new Bus("BUS001", "Orange Travels", "Hyderabad",
                    "Bangalore", "21:00", "06:00", 900, 40, 35),

                new Bus("BUS002", "VRL Travels", "Hyderabad",
                    "Chennai", "20:30", "07:00", 850, 40, 30),

                new Bus("BUS003", "Morning Star", "Hyderabad",
                    "Vijayawada", "22:00", "05:00", 600, 40, 32),

                new Bus("BUS004", "SRS Travels", "Hyderabad",
                    "Visakhapatnam", "19:00", "07:00", 1100, 40, 28),

                new Bus("BUS005", "Kaveri Travels", "Hyderabad",
                    "Ramachandrapuram", "20:00", "06:00", 750, 40, 25),

                new Bus("BUS006", "Orange Travels", "Hyderabad",
                    "Chennai", "21:30", "08:00", 950, 40, 38)
            ));
        }
    }

    public List<Bus> getAllBuses() {
        return busRepository.findAll();
    }

    public List<Bus> searchBuses(String source, String destination) {
        return busRepository
            .findBySourceIgnoreCaseAndDestinationIgnoreCase(
                source, destination);
    }

    public Bus getBus(String busId) {
        return busRepository.findById(busId)
            .orElseThrow(() -> new IllegalArgumentException("Bus not found"));
    }
}
