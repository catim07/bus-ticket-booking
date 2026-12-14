package com.busticket.booking;

import com.busticket.catalog.Trip;
import com.busticket.catalog.TripRepository;
import com.busticket.catalog.TripSeat;
import com.busticket.catalog.TripSeatRepository;
import com.busticket.common.ApiException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {
    private final BookingRepository bookingRepo;
    private final BookingItemRepository itemRepo;
    private final TripRepository tripRepo;
    private final TripSeatRepository tripSeatRepo;
    private final SeatLockService seatLockService;

    public BookingService(
            BookingRepository bookingRepo,
            BookingItemRepository itemRepo,
            TripRepository tripRepo,
            TripSeatRepository tripSeatRepo,
            SeatLockService seatLockService) {
        this.bookingRepo = bookingRepo;
        this.itemRepo = itemRepo;
        this.tripRepo = tripRepo;
        this.tripSeatRepo = tripSeatRepo;
        this.seatLockService = seatLockService;
    }

    public Booking createHoldBooking(Long userId, Long tripId, List<String> rawSeats, String customerName, String phone, String email) {
        if (rawSeats == null || rawSeats.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "NO_SEATS", "Vui lòng chọn ít nhất 1 ghế");
        }
        List<String> seats = rawSeats.stream().distinct().sorted().toList();
        String lockOwner = userId != null ? "u:" + userId : "g:" + UUID.randomUUID();
        List<String> acquired = new ArrayList<>();

        try {
            for (String seat : seats) {
                if (!seatLockService.tryLockSeat(tripId, seat, lockOwner)) {
                    throw new ApiException(HttpStatus.CONFLICT, "SEAT_LOCKED", "Ghế " + seat + " đang được giữ bởi người khác");
                }
                acquired.add(seat);
            }
            return persistBooking(userId, tripId, seats, customerName, phone, email);
        } catch (DataIntegrityViolationException ex) {
            releaseAll(tripId, acquired);
            throw new ApiException(HttpStatus.CONFLICT, "SEAT_TAKEN", "Ghế đã có người đặt");
        } catch (RuntimeException ex) {
            releaseAll(tripId, acquired);
            throw ex;
        }
    }

    @Transactional
    protected Booking persistBooking(Long userId, Long tripId, List<String> seats, String customerName, String phone, String email) {
        Trip trip = tripRepo.findById(tripId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "TRIP_NOT_FOUND", "Không tìm thấy chuyến xe"));

        Instant expiresAt = Instant.now().plus(seatLockService.getHoldMinutes(), ChronoUnit.MINUTES);
        for (String seatNo : seats) {
            TripSeat ts = tripSeatRepo.findByTripIdAndSeatNo(tripId, seatNo)
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "INVALID_SEAT", "Ghế không hợp lệ: " + seatNo));
            if (!"AVAILABLE".equals(ts.getStatus())) {
                throw new ApiException(HttpStatus.CONFLICT, "SEAT_TAKEN", "Ghế " + seatNo + " không còn trống");
            }
            ts.setStatus("HELD");
            ts.setHeldUntil(expiresAt);
            ts.setHeldByUserId(userId);
            tripSeatRepo.save(ts);
        }

        Booking b = new Booking();
        b.setTicketCode("VVT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        b.setUserId(userId);
        b.setTripId(tripId);
        b.setCustomerName(customerName);
        b.setPhone(phone);
        b.setEmail(email);
        b.setTotalAmount(trip.getPrice().multiply(BigDecimal.valueOf(seats.size())));
        b.setStatus("HOLD");
        b.setHoldExpiresAt(expiresAt);
        b = bookingRepo.save(b);

        for (String seatNo : seats) {
            BookingItem item = new BookingItem();
            item.setBookingId(b.getId());
            item.setTripId(tripId);
            item.setSeatNo(seatNo);
            item.setPrice(trip.getPrice());
            item.setActive(true);
            itemRepo.save(item);
        }
        return b;
    }

    @Transactional
    public void cancelBooking(Long bookingId, Long requesterUserId, String requesterRole) {
        Booking b = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "BOOKING_NOT_FOUND", "Không tìm thấy booking"));
        if (!"ADMIN".equals(requesterRole) && (b.getUserId() == null || !b.getUserId().equals(requesterUserId))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Bạn không có quyền hủy booking này");
        }
        expireOrCancelBooking(b, "CANCELLED");
    }

    @Scheduled(fixedDelay = 30000)
    public void releaseExpiredHolds() {
        List<Booking> expired = bookingRepo.findByStatusAndHoldExpiresAtBefore("HOLD", Instant.now());
        for (Booking b : expired) {
            expireSingle(b.getId());
        }
    }

    @Transactional
    public void expireSingle(Long bookingId) {
        bookingRepo.findById(bookingId).ifPresent(b -> {
            if ("HOLD".equals(b.getStatus()) && b.getHoldExpiresAt() != null && b.getHoldExpiresAt().isBefore(Instant.now())) {
                expireOrCancelBooking(b, "EXPIRED");
            }
        });
    }

    private void expireOrCancelBooking(Booking b, String targetStatus) {
        b.setStatus(targetStatus);
        b.setUpdatedAt(Instant.now());
        bookingRepo.save(b);

        List<BookingItem> items = itemRepo.findByBookingId(b.getId());
        for (BookingItem item : items) {
            item.setActive(false);
            itemRepo.save(item);
            tripSeatRepo.findByTripIdAndSeatNo(b.getTripId(), item.getSeatNo()).ifPresent(ts -> {
                ts.setStatus("AVAILABLE");
                ts.setHeldUntil(null);
                ts.setHeldByUserId(null);
                tripSeatRepo.save(ts);
            });
            seatLockService.releaseSeat(b.getTripId(), item.getSeatNo());
        }
    }

    private void releaseAll(Long tripId, List<String> seats) {
        for (String seat : seats) {
            seatLockService.releaseSeat(tripId, seat);
        }
    }
}

