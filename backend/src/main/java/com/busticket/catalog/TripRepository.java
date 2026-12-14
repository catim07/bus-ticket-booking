package com.busticket.catalog;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface TripRepository extends JpaRepository<Trip, Long> {
    @Query("""
        SELECT t FROM Trip t
        WHERE (:from IS NULL OR LOWER(t.route.fromCity) LIKE LOWER(CONCAT('%', :from, '%')))
          AND (:to IS NULL OR LOWER(t.route.toCity) LIKE LOWER(CONCAT('%', :to, '%')))
          AND (:date IS NULL OR t.departureDate = :date)
          AND (:busCompanyId IS NULL OR t.busCompany.id = :busCompanyId)
          AND (:seatType IS NULL OR LOWER(t.seatType) LIKE LOWER(CONCAT('%', :seatType, '%')))
          AND (:maxPrice IS NULL OR t.price <= :maxPrice)
    """)
    Page<Trip> searchTrips(
            @Param("from") String from,
            @Param("to") String to,
            @Param("date") LocalDate date,
            @Param("busCompanyId") Long busCompanyId,
            @Param("seatType") String seatType,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable
    );
}

