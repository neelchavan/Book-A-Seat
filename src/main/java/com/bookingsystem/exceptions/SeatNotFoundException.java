package com.bookingsystem.exceptions;

public class SeatNotFoundException extends RuntimeException {
    public SeatNotFoundException(String seatNumber) {
        super("Seat Not Found " + seatNumber);
    }
}