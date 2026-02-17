package com.bookingsystem.dtos;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SeatBookingResponse {
    private String seatNumber;
    private String status;
    private String message;
}
