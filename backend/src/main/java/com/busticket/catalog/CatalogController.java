package com.busticket.catalog;

import com.busticket.common.ApiException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class CatalogController {
    private final BusCompanyRepository busCompanyRepo;
    private final StationRepository stationRepo;
    private final RouteRepository routeRepo;
    private final TripRepository tripRepo;
    private final TripSeatRepository tripSeatRepo;

    public CatalogController(
            BusCompanyRepository busCompanyRepo,
            StationRepository stationRepo,
            RouteRepository routeRepo,
            TripRepository tripRepo,
            TripSeatRepository tripSeatRepo) {
        this.busCompanyRepo = busCompanyRepo;
        this.stationRepo = stationRepo;
        this.routeRepo = routeRepo;
        this.tripRepo = tripRepo;
        this.tripSeatRepo = tripSeatRepo;
    }

    @GetMapping("/catalog/bus-companies")
    public List<BusCompany> busCompanies() {
        return busCompanyRepo.findAll();
    }

    @GetMapping("/catalog/stations")
    public List<Station> stations() {
        return stationRepo.findAll();
    }

    @GetMapping("/catalog/routes")
    public List<Route> routes() {
        return routeRepo.findAll();
    }

    @GetMapping("/trips")
    public Page<Trip> searchTrips(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) LocalDate date,
            @RequestParam(required = false) Long busCompanyId,
            @RequestParam(required = false) String seatType,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "departureTime") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        String fromFilter = (from == null || from.isBlank()) ? "" : from;
        String toFilter = (to == null || to.isBlank()) ? "" : to;
        String seatFilter = (seatType == null || seatType.isBlank()) ? "" : seatType;
        return tripRepo.searchTrips(fromFilter, toFilter, date, busCompanyId, seatFilter, maxPrice, PageRequest.of(page, size, sort));
    }

    public record TripDetailResponse(Trip trip, List<TripSeat> seats) {}

    @GetMapping("/trips/{id}")
    public TripDetailResponse tripDetail(@PathVariable Long id) {
        Trip trip = tripRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "TRIP_NOT_FOUND", "Không tìm thấy chuyến xe"));
        return new TripDetailResponse(trip, tripSeatRepo.findByTripIdOrderBySeatNoAsc(id));
    }
}

