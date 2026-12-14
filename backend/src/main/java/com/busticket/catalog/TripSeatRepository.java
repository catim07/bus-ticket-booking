package com.busticket.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TripSeatRepository extends JpaRepository<TripSeat, Long> {
    List<TripSeat> findByTripIdOrderBySeatNoAsc(Long tripId);
    Optional<TripSeat> findByTripIdAndSeatNo(Long tripId, String seatNo);
}

