package com.busticket.auth;

import com.busticket.common.ApiException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.Instant;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final RefreshTokenRepository refreshRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final StringRedisTemplate redis;
    private final long refreshExpSeconds;

    public AuthController(
            UserRepository userRepo,
            RoleRepository roleRepo,
            RefreshTokenRepository refreshRepo,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            StringRedisTemplate redis,
            @Value("${app.jwt.refresh-expiration-seconds}") long refreshExpSeconds) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.refreshRepo = refreshRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.redis = redis;
        this.refreshExpSeconds = refreshExpSeconds;
    }

    public record RegisterRequest(@Email @NotBlank String email, @NotBlank String password, @NotBlank String fullName, String phone) {}
    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}
    public record AuthResponse(String accessToken, String refreshToken, String role, String fullName) {}

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public AuthResponse register(@Valid @RequestBody RegisterRequest req) {
        if (userRepo.existsByEmail(req.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "EMAIL_EXISTS", "Email đã được đăng ký");
        }
        Role customerRole = roleRepo.findByName("CUSTOMER")
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "ROLE_MISSING", "Thiếu role CUSTOMER"));
        User u = new User();
        u.setEmail(req.email());
        u.setPasswordHash(passwordEncoder.encode(req.password()));
        u.setFullName(req.fullName());
        u.setPhone(req.phone());
        u.setRole(customerRole);
        userRepo.save(u);
        return issueTokens(u);
    }

    @PostMapping("/login")
    @Transactional
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        String rateKey = "rl:login:" + req.email().toLowerCase();
        Long attempts = redis.opsForValue().increment(rateKey);
        if (attempts != null && attempts == 1L) {
            redis.expire(rateKey, Duration.ofMinutes(1));
        }
        if (attempts != null && attempts > 10L) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "RATE_LIMITED", "Thử đăng nhập quá nhiều lần, vui lòng đợi 1 phút");
        }

        User u = userRepo.findByEmail(req.email())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Sai email hoặc mật khẩu"));
        if (!passwordEncoder.matches(req.password(), u.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Sai email hoặc mật khẩu");
        }
        redis.delete(rateKey);
        return issueTokens(u);
    }

    @PostMapping("/refresh")
    @Transactional
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest req) {
        String hash = jwtService.hashToken(req.refreshToken());
        RefreshToken existing = refreshRepo.findByTokenHash(hash)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_REFRESH", "Refresh token không hợp lệ"));
        if (existing.isRevoked() || existing.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "EXPIRED_REFRESH", "Refresh token đã hết hạn");
        }
        existing.setRevoked(true);
        refreshRepo.save(existing);
        return issueTokens(existing.getUser());
    }

    private AuthResponse issueTokens(User u) {
        String access = jwtService.generateAccessToken(u);
        String rawRefresh = jwtService.generateOpaqueRefreshToken();
        RefreshToken rt = new RefreshToken();
        rt.setUser(u);
        rt.setTokenHash(jwtService.hashToken(rawRefresh));
        rt.setExpiresAt(Instant.now().plusSeconds(refreshExpSeconds));
        refreshRepo.save(rt);
        return new AuthResponse(access, rawRefresh, u.getRole().getName(), u.getFullName());
    }
}

