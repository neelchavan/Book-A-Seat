package com.bookingsystem.services;

import com.bookingsystem.dtos.SeatBookingRequest;
import com.bookingsystem.dtos.SeatBookingResponse;

public interface SeatBookingService {
    SeatBookingResponse bookSeat(SeatBookingRequest request);
}
