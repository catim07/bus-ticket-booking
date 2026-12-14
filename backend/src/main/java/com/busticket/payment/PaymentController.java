package com.busticket.payment;

import com.busticket.auth.JwtAuthFilter;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private final PaymentService paymentService;
    private final SandboxPaymentProvider sandboxProvider;

    public PaymentController(PaymentService paymentService, SandboxPaymentProvider sandboxProvider) {
        this.paymentService = paymentService;
        this.sandboxProvider = sandboxProvider;
    }

    public record CreatePaymentRequest(@NotNull Long bookingId) {}
    public record WebhookRequest(@NotBlank String providerRef, @NotBlank String status) {}
    public record SandboxConfirmRequest(@NotBlank String providerRef) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Payment create(@AuthenticationPrincipal JwtAuthFilter.AuthPrincipal principal,
                          @Valid @RequestBody CreatePaymentRequest req) {
        return paymentService.createPendingPayment(req.bookingId(), principal.userId(), principal.role());
    }

    @PostMapping("/sandbox/confirm")
    public Payment confirmSandbox(@Valid @RequestBody SandboxConfirmRequest req) {
        String payload = "{\"providerRef\":\"" + req.providerRef() + "\",\"status\":\"SUCCEEDED\"}";
        String sig = sandboxProvider.sign(payload);
        return paymentService.handleWebhook(req.providerRef(), "sbx-" + req.providerRef(), payload, sig);
    }

    @PostMapping("/webhook")
    public Payment webhook(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestHeader("X-Signature") String signature,
            @RequestBody String rawPayload,
            @RequestParam String providerRef) {
        return paymentService.handleWebhook(providerRef, idempotencyKey, rawPayload, signature);
    }
}

