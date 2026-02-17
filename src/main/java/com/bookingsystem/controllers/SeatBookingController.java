package com.bookingsystem.controllers;

import com.bookingsystem.dtos.SeatBookingRequest;
import com.bookingsystem.dtos.SeatBookingResponse;
import com.bookingsystem.services.SeatBookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
public class SeatBookingController {

    private final SeatBookingService seatBookingService;

    @PostMapping("/book")
    public ResponseEntity<SeatBookingResponse> bookSeat(
            @Valid @RequestBody SeatBookingRequest request) {

        return ResponseEntity.ok(seatBookingService.bookSeat(request));
    }
}
