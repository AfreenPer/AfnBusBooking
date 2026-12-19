package com.afn.busbooking.repository;

import com.afn.busbooking.model.BookedSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface BookedSeatRepository extends JpaRepository<BookedSeat, Long> {

    boolean existsByBus_BusIdAndJourneyDateAndSeatNumber(
            String busId, LocalDate journeyDate, int seatNumber);

    List<BookedSeat> findByBooking_Id(Long bookingId);

    List<BookedSeat> findByBus_BusIdAndJourneyDate(
            String busId, LocalDate journeyDate);
}
