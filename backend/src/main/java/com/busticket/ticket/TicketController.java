package com.busticket.ticket;

import com.busticket.booking.Booking;
import com.busticket.booking.BookingItem;
import com.busticket.booking.BookingItemRepository;
import com.busticket.booking.BookingRepository;
import com.busticket.common.ApiException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tickets")
public class TicketController {
    private final BookingRepository bookingRepo;
    private final BookingItemRepository itemRepo;

    public TicketController(BookingRepository bookingRepo, BookingItemRepository itemRepo) {
        this.bookingRepo = bookingRepo;
        this.itemRepo = itemRepo;
    }

    public record TicketCheckRequest(@NotBlank String ticketCode, @NotBlank String phoneOrEmail) {}
    public record TicketCheckResponse(Booking booking, List<BookingItem> items) {}

    @PostMapping("/check")
    public TicketCheckResponse check(@Valid @RequestBody TicketCheckRequest req) {
        Booking b = bookingRepo.findByTicketCode(req.ticketCode().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "TICKET_NOT_FOUND", "Không tìm thấy vé"));
        String contact = req.phoneOrEmail().trim();
        boolean match = contact.equalsIgnoreCase(b.getPhone())
                || (b.getEmail() != null && contact.equalsIgnoreCase(b.getEmail()));
        if (!match) {
            throw new ApiException(HttpStatus.NOT_FOUND, "TICKET_NOT_FOUND", "Không tìm thấy vé khớp với thông tin");
        }
        return new TicketCheckResponse(b, itemRepo.findByBookingId(b.getId()));
    }
}

