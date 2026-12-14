package com.busticket;

import com.busticket.auth.AuthController;
import com.busticket.booking.Booking;
import com.busticket.booking.BookingService;
import com.busticket.catalog.BusCompany;
import com.busticket.catalog.TripSeat;
import com.busticket.catalog.TripSeatRepository;
import com.busticket.payment.Payment;
import com.busticket.payment.PaymentEventRepository;
import com.busticket.payment.PaymentService;
import com.busticket.payment.SandboxPaymentProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class BackendIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:7-alpine").withExposedPorts(6379);

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", postgres::getJdbcUrl);
        r.add("spring.datasource.username", postgres::getUsername);
        r.add("spring.datasource.password", postgres::getPassword);
        r.add("spring.data.redis.host", redis::getHost);
        r.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
    }

    @LocalServerPort int port;
    RestTemplate rest = new RestTemplate();
    private String url(String path) { return "http://localhost:" + port + path; }
    @Autowired BookingService bookingService;
    @Autowired PaymentService paymentService;
    @Autowired SandboxPaymentProvider sandboxProvider;
    @Autowired PaymentEventRepository paymentEventRepo;
    @Autowired TripSeatRepository tripSeatRepo;
    @Autowired com.busticket.auth.UserRepository userRepo;
    @Autowired org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Test
    void searchTrips_registerLoginRefresh_andIdorChecks() {
        // 1. Search trips
        ResponseEntity<String> tripsRes = rest.getForEntity(url("/api/v1/trips?from=TP.HCM&page=0&size=5"), String.class);
        assertThat(tripsRes.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(tripsRes.getBody()).contains("TP.HCM");

        // 2. Register + Login + Refresh
        var regReq = new AuthController.RegisterRequest("usera@example.com", "Pass123!", "User A", "0909000111");
        ResponseEntity<AuthController.AuthResponse> regRes = rest.postForEntity(url("/api/v1/auth/register"), regReq, AuthController.AuthResponse.class);
        assertThat(regRes.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        String tokenA = regRes.getBody().accessToken();
        String refreshA = regRes.getBody().refreshToken();

        var refRes = rest.postForEntity(url("/api/v1/auth/refresh"), new AuthController.RefreshRequest(refreshA), AuthController.AuthResponse.class);
        assertThat(refRes.getStatusCode()).isEqualTo(HttpStatus.OK);

        // User A creates booking
        HttpHeaders headersA = new HttpHeaders();
        headersA.setBearerAuth(tokenA);
        var createBody = new com.busticket.booking.BookingController.CreateBookingRequest(1L, List.of("A1"), "User A", "0909000111", "usera@example.com");
        ResponseEntity<Booking> bRes = rest.exchange(url("/api/v1/bookings"), HttpMethod.POST, new HttpEntity<>(createBody, headersA), Booking.class);
        assertThat(bRes.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Long bookingId = bRes.getBody().getId();

        // Register User B -> IDOR check on User A's booking
        var regB = new AuthController.RegisterRequest("userb@example.com", "Pass123!", "User B", "0909000222");
        String tokenB = rest.postForEntity(url("/api/v1/auth/register"), regB, AuthController.AuthResponse.class).getBody().accessToken();
        HttpHeaders headersB = new HttpHeaders();
        headersB.setBearerAuth(tokenB);
        try {
            rest.exchange(url("/api/v1/bookings/" + bookingId), HttpMethod.GET, new HttpEntity<>(headersB), String.class);
            org.assertj.core.api.Assertions.fail("Expected 403 Forbidden");
        } catch (HttpClientErrorException e) {
            assertThat(e.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }

        // Operator 1 cannot update BusCompany 2
        var opUser = userRepo.findByEmail("operator@example.com").orElseThrow();
        opUser.setPasswordHash(passwordEncoder.encode("Password123!"));
        userRepo.save(opUser);
        var loginOp = new AuthController.LoginRequest("operator@example.com", "Password123!");
        String tokenOp = rest.postForEntity(url("/api/v1/auth/login"), loginOp, AuthController.AuthResponse.class).getBody().accessToken();
        HttpHeaders headersOp = new HttpHeaders();
        headersOp.setBearerAuth(tokenOp);
        BusCompany patch = new BusCompany();
        patch.setName("Hacked");
        try {
            rest.exchange(url("/api/v1/admin/bus-companies/2"), HttpMethod.PUT, new HttpEntity<>(patch, headersOp), String.class);
            org.assertj.core.api.Assertions.fail("Expected 403 Forbidden");
        } catch (HttpClientErrorException e) {
            assertThat(e.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        }
    }

    @Test
    void concurrency_100ThreadsSameSeat_onlyOneSucceeds() throws Exception {
        int threads = 100;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger conflict = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    bookingService.createHoldBooking(1L, 2L, List.of("B2"), "Concurrent User", "0901112222", null);
                    success.incrementAndGet();
                } catch (Exception e) {
                    conflict.incrementAndGet();
                }
            });
        }
        ready.await();
        start.countDown();
        pool.shutdown();
        pool.awaitTermination(30, TimeUnit.SECONDS);

        assertThat(success.get()).isEqualTo(1);
        assertThat(conflict.get()).isEqualTo(threads - 1);
    }

    @Test
    void webhookIdempotent_andLateWebhookAfterExpiry() {
        Booking b = bookingService.createHoldBooking(1L, 3L, List.of("C1"), "Webhook User", "0908887777", null);
        Payment p = paymentService.createPendingPayment(b.getId(), 1L, "CUSTOMER");

        String payload = "{\"providerRef\":\"" + p.getProviderRef() + "\",\"status\":\"SUCCEEDED\"}";
        String sig = sandboxProvider.sign(payload);
        String idemKey = "idem-" + p.getProviderRef();

        // Send 5 times -> only 1 event recorded
        for (int i = 0; i < 5; i++) {
            paymentService.handleWebhook(p.getProviderRef(), idemKey, payload, sig);
        }
        assertThat(paymentEventRepo.count()).isEqualTo(1);

        // Expire hold + late webhook
        Booking b2 = bookingService.createHoldBooking(1L, 3L, List.of("C2"), "Late User", "0908887778", null);
        Payment p2 = paymentService.createPendingPayment(b2.getId(), 1L, "CUSTOMER");
        b2.setHoldExpiresAt(Instant.now().minusSeconds(60));
        // Cancel/expire before webhook arrives
        bookingService.cancelBooking(b2.getId(), 1L, "CUSTOMER");

        TripSeat seatC2 = tripSeatRepo.findByTripIdAndSeatNo(3L, "C2").orElseThrow();
        assertThat(seatC2.getStatus()).isEqualTo("AVAILABLE");

        String payload2 = "{\"providerRef\":\"" + p2.getProviderRef() + "\",\"status\":\"SUCCEEDED\"}";
        Payment res2 = paymentService.handleWebhook(p2.getProviderRef(), "idem-" + p2.getProviderRef(), payload2, sandboxProvider.sign(payload2));
        assertThat(res2.isNeedsReconciliation()).isTrue();
        assertThat(tripSeatRepo.findByTripIdAndSeatNo(3L, "C2").orElseThrow().getStatus()).isEqualTo("AVAILABLE");
    }
}

