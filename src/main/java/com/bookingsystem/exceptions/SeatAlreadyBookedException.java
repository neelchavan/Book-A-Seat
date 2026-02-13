package com.bookingsystem.exceptions;

public class SeatAlreadyBookedException extends RuntimeException {
    public SeatAlreadyBookedException(String seatNumber){
        super(seatNumber+" Seat is already boooked");
    }
}
