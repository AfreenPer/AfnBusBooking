package com.afn.busbooking.controller;

import com.afn.busbooking.dto.BusSearchResponse;
import com.afn.busbooking.model.Bus;
import com.afn.busbooking.model.BookedSeat;
import com.afn.busbooking.repository.BookedSeatRepository;
import com.afn.busbooking.service.BusService;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/buses")
@CrossOrigin(origins = "*")
public class BusController {

    private final BusService busService;
    private final BookedSeatRepository bookedSeatRepository;

    public BusController(
            BusService busService,
            BookedSeatRepository bookedSeatRepository) {
        this.busService = busService;
        this.bookedSeatRepository = bookedSeatRepository;
    }

    @GetMapping
    public List<Bus> getAllBuses() {
        return busService.getAllBuses();
    }

    @GetMapping("/search")
    public List<BusSearchResponse> searchBuses(
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam LocalDate journeyDate) {

        if (source.isBlank() || destination.isBlank()) {
            throw new IllegalArgumentException(
                    "Source and destination are required");
        }

        if (source.equalsIgnoreCase(destination)) {
            throw new IllegalArgumentException(
                    "Source and destination cannot be the same");
        }

        List<Bus> buses =
                busService.searchBuses(source, destination);

        return buses.stream().map(bus -> {

            List<BookedSeat> bookedSeats =
                    bookedSeatRepository
                            .findByBus_BusIdAndJourneyDate(
                                    bus.getBusId(), journeyDate);

            int availableSeats =
                    bus.getTotalSeats() - bookedSeats.size();

            return new BusSearchResponse(
                    bus.getBusId(),
                    bus.getBusName(),
                    bus.getSource(),
                    bus.getDestination(),
                    bus.getDepartureTime(),
                    bus.getArrivalTime(),
                    bus.getFare(),
                    bus.getTotalSeats(),
                    availableSeats
            );

        }).toList();
    }

    @GetMapping("/{busId}/booked-seats")
    public List<Integer> getBookedSeats(
            @PathVariable String busId,
            @RequestParam LocalDate journeyDate) {

        List<BookedSeat> bookedSeats =
                bookedSeatRepository.findByBus_BusIdAndJourneyDate(
                        busId, journeyDate);

        return bookedSeats.stream()
                .map(BookedSeat::getSeatNumber)
                .toList();
    }
}
