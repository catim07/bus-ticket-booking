package com.busticket.booking;

import com.busticket.auth.JwtAuthFilter;
import com.busticket.common.ApiException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {
    private final BookingService bookingService;
    private final BookingRepository bookingRepo;
    private final BookingItemRepository itemRepo;

    public BookingController(BookingService bookingService, BookingRepository bookingRepo, BookingItemRepository itemRepo) {
        this.bookingService = bookingService;
        this.bookingRepo = bookingRepo;
        this.itemRepo = itemRepo;
    }

    public record CreateBookingRequest(
            @NotNull Long tripId,
            @NotEmpty List<String> seats,
            @NotBlank String customerName,
            @NotBlank String phone,
            String email
    ) {}

    public record BookingDetailResponse(Booking booking, List<BookingItem> items) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Booking create(@AuthenticationPrincipal JwtAuthFilter.AuthPrincipal principal,
                          @Valid @RequestBody CreateBookingRequest req) {
        return bookingService.createHoldBooking(principal.userId(), req.tripId(), req.seats(), req.customerName(), req.phone(), req.email());
    }

    @GetMapping("/my")
    public List<Booking> myBookings(@AuthenticationPrincipal JwtAuthFilter.AuthPrincipal principal) {
        return bookingRepo.findByUserIdOrderByCreatedAtDesc(principal.userId());
    }

    @GetMapping("/{id}")
    public BookingDetailResponse getOne(@AuthenticationPrincipal JwtAuthFilter.AuthPrincipal principal,
                                        @PathVariable Long id) {
        Booking b = bookingRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "BOOKING_NOT_FOUND", "Không tìm thấy booking"));
        if (!"ADMIN".equals(principal.role()) && (b.getUserId() == null || !b.getUserId().equals(principal.userId()))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Không có quyền xem booking này");
        }
        return new BookingDetailResponse(b, itemRepo.findByBookingId(id));
    }

    @PostMapping("/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@AuthenticationPrincipal JwtAuthFilter.AuthPrincipal principal,
                       @PathVariable Long id) {
        bookingService.cancelBooking(id, principal.userId(), principal.role());
    }
}

