package com.busticket.catalog;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "trip_seats")
public class TripSeat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trip_id", nullable = false)
    private Long tripId;

    @Column(name = "seat_no", nullable = false)
    private String seatNo;

    @Column(nullable = false)
    private String status;

    @Column(name = "held_until")
    private Instant heldUntil;

    @Column(name = "held_by_user_id")
    private Long heldByUserId;

    public Long getId() { return id; }
    public Long getTripId() { return tripId; }
    public void setTripId(Long tripId) { this.tripId = tripId; }
    public String getSeatNo() { return seatNo; }
    public void setSeatNo(String seatNo) { this.seatNo = seatNo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getHeldUntil() { return heldUntil; }
    public void setHeldUntil(Instant heldUntil) { this.heldUntil = heldUntil; }
    public Long getHeldByUserId() { return heldByUserId; }
    public void setHeldByUserId(Long heldByUserId) { this.heldByUserId = heldByUserId; }
}

