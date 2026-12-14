package com.afn.busbooking.controller;

import com.afn.busbooking.model.Bus;
import com.afn.busbooking.service.BusService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/buses")
@CrossOrigin(origins = "*")
public class BusController {

    private final BusService busService;

    public BusController(BusService busService) {
        this.busService = busService;
    }

    @GetMapping
    public List<Bus> getAllBuses() {
        return busService.getAllBuses();
    }

    @GetMapping("/search")
    public List<Bus> searchBuses(
            @RequestParam String destination) {

        return busService.searchBuses(destination);
    }
}