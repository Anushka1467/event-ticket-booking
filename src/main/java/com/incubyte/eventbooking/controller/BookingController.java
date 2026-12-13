package com.incubyte.eventbooking.controller;

import com.incubyte.eventbooking.dto.booking.BookingRequest;
import com.incubyte.eventbooking.dto.booking.BookingResponse;
import com.incubyte.eventbooking.entity.User;
import com.incubyte.eventbooking.service.BookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/events/{id}/book")
    public ResponseEntity<BookingResponse> bookEvent(
            @AuthenticationPrincipal User user,
            @PathVariable String id,
            @Valid @RequestBody BookingRequest request) {
        BookingResponse response = bookingService.bookEvent(user.getId(), id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/bookings/me")
    public ResponseEntity<List<BookingResponse>> getUserBookings(
            @AuthenticationPrincipal User user) {
        List<BookingResponse> bookings = bookingService.getUserBookings(user.getId());
        return ResponseEntity.ok(bookings);
    }

    @PostMapping("/bookings/{id}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @AuthenticationPrincipal User user,
            @PathVariable String id) {
        BookingResponse response = bookingService.cancelBooking(user.getId(), id);
        return ResponseEntity.ok(response);
    }
}
