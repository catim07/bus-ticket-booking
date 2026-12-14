package com.busticket.booking;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class SeatLockService {
    private final StringRedisTemplate redis;
    private final long holdMinutes;

    public SeatLockService(
            StringRedisTemplate redis,
            @Value("${app.seat-hold-minutes:10}") long holdMinutes) {
        this.redis = redis;
        this.holdMinutes = holdMinutes;
    }

    public boolean tryLockSeat(Long tripId, String seatNo, String lockOwner) {
        String key = key(tripId, seatNo);
        Boolean ok = redis.opsForValue().setIfAbsent(key, lockOwner, Duration.ofMinutes(holdMinutes));
        return Boolean.TRUE.equals(ok);
    }

    public void releaseSeat(Long tripId, String seatNo) {
        redis.delete(key(tripId, seatNo));
    }

    public long getHoldMinutes() {
        return holdMinutes;
    }

    private String key(Long tripId, String seatNo) {
        return "seat_lock:" + tripId + ":" + seatNo;
    }
}

