package com.busticket.payment;

import com.busticket.booking.Booking;
import com.busticket.booking.BookingItem;
import com.busticket.booking.BookingItemRepository;
import com.busticket.booking.BookingRepository;
import com.busticket.catalog.TripSeatRepository;
import com.busticket.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepo;
    private final PaymentEventRepository eventRepo;
    private final BookingRepository bookingRepo;
    private final BookingItemRepository itemRepo;
    private final TripSeatRepository tripSeatRepo;
    private final PaymentProvider provider;

    public PaymentService(
            PaymentRepository paymentRepo,
            PaymentEventRepository eventRepo,
            BookingRepository bookingRepo,
            BookingItemRepository itemRepo,
            TripSeatRepository tripSeatRepo,
            PaymentProvider provider) {
        this.paymentRepo = paymentRepo;
        this.eventRepo = eventRepo;
        this.bookingRepo = bookingRepo;
        this.itemRepo = itemRepo;
        this.tripSeatRepo = tripSeatRepo;
        this.provider = provider;
    }

    @Transactional
    public Payment createPendingPayment(Long bookingId, Long requesterUserId, String role) {
        Booking b = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "BOOKING_NOT_FOUND", "Không tìm thấy booking"));
        if (!"ADMIN".equals(role) && (b.getUserId() == null || !b.getUserId().equals(requesterUserId))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Không có quyền thanh toán booking này");
        }
        if (!"HOLD".equals(b.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT, "BOOKING_NOT_HOLD", "Booking không ở trạng thái giữ chỗ");
        }
        Payment p = new Payment();
        p.setBookingId(b.getId());
        p.setProvider(provider.name());
        p.setProviderRef(provider.createPaymentReference(b.getId(), b.getTotalAmount()));
        p.setAmount(b.getTotalAmount());
        p.setStatus("PENDING");
        return paymentRepo.save(p);
    }

    @Transactional
    public Payment handleWebhook(String providerRef, String idempotencyKey, String rawPayload, String signature) {
        if (!provider.verifySignature(rawPayload, signature)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_SIGNATURE", "Chữ ký webhook không hợp lệ");
        }
        if (eventRepo.existsByIdempotencyKey(idempotencyKey)) {
            return paymentRepo.findByProviderRef(providerRef)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PAYMENT_NOT_FOUND", "Không tìm thấy payment"));
        }

        Payment p = paymentRepo.findByProviderRef(providerRef)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PAYMENT_NOT_FOUND", "Không tìm thấy payment"));

        PaymentEvent ev = new PaymentEvent();
        ev.setPaymentId(p.getId());
        ev.setIdempotencyKey(idempotencyKey);
        ev.setEventType("PAYMENT_SUCCEEDED");
        ev.setPayload(rawPayload);
        eventRepo.save(ev);

        Booking b = bookingRepo.findById(p.getBookingId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "BOOKING_NOT_FOUND", "Không tìm thấy booking"));

        if (!"HOLD".equals(b.getStatus())) {
            // Webhook tới trễ khi giữ chỗ đã hết hạn hoặc đã hủy -> tạo case đối soát, không bán ghế 2 lần
            p.setStatus("SUCCEEDED");
            p.setNeedsReconciliation(true);
            p.setUpdatedAt(Instant.now());
            return paymentRepo.save(p);
        }

        p.setStatus("SUCCEEDED");
        p.setUpdatedAt(Instant.now());
        paymentRepo.save(p);

        b.setStatus("CONFIRMED");
        b.setUpdatedAt(Instant.now());
        bookingRepo.save(b);

        List<BookingItem> items = itemRepo.findByBookingId(b.getId());
        for (BookingItem item : items) {
            tripSeatRepo.findByTripIdAndSeatNo(b.getTripId(), item.getSeatNo()).ifPresent(ts -> {
                ts.setStatus("BOOKED");
                ts.setHeldUntil(null);
                tripSeatRepo.save(ts);
            });
        }
        return p;
    }
}

