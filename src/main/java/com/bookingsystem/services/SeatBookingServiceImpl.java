package com.bookingsystem.services;

import com.bookingsystem.dtos.SeatBookingRequest;
import com.bookingsystem.dtos.SeatBookingResponse;
import com.bookingsystem.entities.Seat;
import com.bookingsystem.enums.SeatStatus;
import com.bookingsystem.exceptions.SeatAlreadyBookedException;
import com.bookingsystem.exceptions.SeatNotFoundException;
import com.bookingsystem.repositories.SeatRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SeatBookingServiceImpl implements SeatBookingService {

    private final SeatRepository seatRepository;

    @Override
    @Transactional
    public SeatBookingResponse bookSeat(SeatBookingRequest request) {

        Seat seat = seatRepository.findBySeatNumber(request.getSeatNumber())
                .orElseThrow(() -> new SeatNotFoundException(request.getSeatNumber()));

        if (seat.getStatus() == SeatStatus.BOOKED) {
            throw new SeatAlreadyBookedException(request.getSeatNumber());
        }

        seat.setStatus(SeatStatus.BOOKED);
        seat.setBookedBy(request.getUserId());

        seatRepository.save(seat);

        return SeatBookingResponse.builder()
                .seatNumber(seat.getSeatNumber())
                .status(seat.getStatus().name())
                .message("Seat booked successfully")
                .build();
    }
}
