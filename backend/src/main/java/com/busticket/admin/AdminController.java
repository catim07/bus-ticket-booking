package com.busticket.admin;

import com.busticket.auth.JwtAuthFilter;
import com.busticket.booking.Booking;
import com.busticket.booking.BookingRepository;
import com.busticket.catalog.*;
import com.busticket.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {
    private final BookingRepository bookingRepo;
    private final BusCompanyRepository busCompanyRepo;
    private final StationRepository stationRepo;
    private final RouteRepository routeRepo;
    private final TripRepository tripRepo;

    public AdminController(
            BookingRepository bookingRepo,
            BusCompanyRepository busCompanyRepo,
            StationRepository stationRepo,
            RouteRepository routeRepo,
            TripRepository tripRepo) {
        this.bookingRepo = bookingRepo;
        this.busCompanyRepo = busCompanyRepo;
        this.stationRepo = stationRepo;
        this.routeRepo = routeRepo;
        this.tripRepo = tripRepo;
    }

    @GetMapping("/bookings")
    public List<Booking> allBookings(@AuthenticationPrincipal JwtAuthFilter.AuthPrincipal principal) {
        if (!"ADMIN".equals(principal.role())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Chỉ ADMIN được xem toàn bộ booking");
        }
        return bookingRepo.findAll();
    }

    @PutMapping("/bus-companies/{id}")
    public BusCompany updateBusCompany(@AuthenticationPrincipal JwtAuthFilter.AuthPrincipal principal,
                                       @PathVariable Long id,
                                       @RequestBody BusCompany req) {
        if ("OPERATOR".equals(principal.role()) && (principal.busCompanyId() == null || !principal.busCompanyId().equals(id))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Operator chỉ được sửa nhà xe của mình");
        }
        BusCompany bc = busCompanyRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Không tìm thấy nhà xe"));
        if (req.getName() != null) bc.setName(req.getName());
        if (req.getAddress() != null) bc.setAddress(req.getAddress());
        if (req.getPhone() != null) bc.setPhone(req.getPhone());
        return busCompanyRepo.save(bc);
    }

    @PostMapping("/stations")
    @ResponseStatus(HttpStatus.CREATED)
    public Station createStation(@RequestBody Station s) {
        return stationRepo.save(s);
    }

    @PostMapping("/routes")
    @ResponseStatus(HttpStatus.CREATED)
    public Route createRoute(@RequestBody Route r) {
        return routeRepo.save(r);
    }

    @GetMapping("/trips")
    public List<Trip> allTrips() {
        return tripRepo.findAll();
    }
}

