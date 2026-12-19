package com.afn.busbooking.repository;

import com.afn.busbooking.model.Bus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BusRepository extends JpaRepository<Bus, String> {

    List<Bus> findBySourceIgnoreCaseAndDestinationIgnoreCase(
            String source, String destination);
}
