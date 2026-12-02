package com.ticketing.booking_service.controller;

import com.ticketing.booking_service.service.BookingService;
import com.ticketing.booking_service.service.SeatLockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/seats")
@RequiredArgsConstructor
public class SeatLockController {

    private final SeatLockService seatLockService;
    private final BookingService bookingService;

    @GetMapping("/{eventId}/unavailable")
    public ResponseEntity<Map<String, Object>> getUnavailableSeats(@PathVariable Long eventId) {
        Set<Long> bookedSeatIds = bookingService.getBookedSeatIds(eventId);
        Set<Long> lockedSeatIds = seatLockService.getLockedSeatIds(eventId);

        return ResponseEntity.ok(Map.of(
                "eventId", eventId,
                "bookedSeatIds", bookedSeatIds,
                "lockedSeatIds", lockedSeatIds
        ));
    }

    // Check if a specific seat is locked or booked — frontend uses this to grey out seats on the map
    @GetMapping("/{eventId}/{seatId}/status")
    public ResponseEntity<Map<String, Object>> getSeatStatus(
            @PathVariable Long eventId,
            @PathVariable Long seatId) {

        boolean booked = bookingService.getBookedSeatIds(eventId).contains(seatId);
        boolean locked = booked || seatLockService.isSeatLocked(eventId, seatId);
        Long ttl = (!booked && locked) ? seatLockService.getRemainingTTL(eventId, seatId) : null;

        return ResponseEntity.ok(Map.of(
                "seatId", seatId,
                "eventId", eventId,
                "booked", booked,
                "locked", locked,
                "remainingTtlSeconds", ttl != null ? ttl : 0
        ));
    }
}