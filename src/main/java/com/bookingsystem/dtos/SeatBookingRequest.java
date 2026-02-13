package com.bookingsystem.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class SeatBookingRequest {

    @NotBlank
    private String seatNumber;
    @NotBlank
    private String userId;
}
