package com.bookingsystem.services;

import com.bookingsystem.dtos.SeatBookingRequest;
import com.bookingsystem.dtos.SeatBookingResponse;
import com.bookingsystem.entities.Seat;
import com.bookingsystem.enums.SeatStatus;
import com.bookingsystem.exceptions.SeatAlreadyBookedException;
import com.bookingsystem.exceptions.SeatNotFoundException;
import com.bookingsystem.repositories.SeatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SeatBookingServiceImpl Tests")
class SeatBookingServiceImplTest {

    @Mock
    private SeatRepository seatRepository;

    @InjectMocks
    private SeatBookingServiceImpl seatBookingService;

    private SeatBookingRequest validRequest;
    private Seat availableSeat;
    private Seat bookedSeat;

    @BeforeEach
    void setUp() {
        validRequest = new SeatBookingRequest();
        validRequest.setSeatNumber("A1");
        validRequest.setUserId("user123");

        availableSeat = Seat.builder()
                .id(1L)
                .seatNumber("A1")
                .status(SeatStatus.AVAILABLE)
                .bookedBy(null)
                .version(0L)
                .build();

        bookedSeat = Seat.builder()
                .id(2L)
                .seatNumber("B1")
                .status(SeatStatus.BOOKED)
                .bookedBy("user456")
                .version(1L)
                .build();
    }

    @Nested
    @DisplayName("Successful Booking Scenarios")
    class SuccessfulBookingTests {

        @Test
        @DisplayName("Should successfully book an available seat")
        void shouldBookAvailableSeat() {
            // Given
            when(seatRepository.findBySeatNumber("A1")).thenReturn(Optional.of(availableSeat));
            when(seatRepository.save(any(Seat.class))).thenReturn(availableSeat);

            // When
            SeatBookingResponse response = seatBookingService.bookSeat(validRequest);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getSeatNumber()).isEqualTo("A1");
            assertThat(response.getStatus()).isEqualTo("BOOKED");
            assertThat(response.getMessage()).isEqualTo("Seat booked successfully");

            verify(seatRepository).findBySeatNumber("A1");
            verify(seatRepository).save(any(Seat.class));
        }

        @Test
        @DisplayName("Should update seat status to BOOKED")
        void shouldUpdateSeatStatusToBooked() {
            // Given
            when(seatRepository.findBySeatNumber("A1")).thenReturn(Optional.of(availableSeat));
            when(seatRepository.save(any(Seat.class))).thenReturn(availableSeat);

            ArgumentCaptor<Seat> seatCaptor = ArgumentCaptor.forClass(Seat.class);

            // When
            seatBookingService.bookSeat(validRequest);

            // Then
            verify(seatRepository).save(seatCaptor.capture());
            Seat savedSeat = seatCaptor.getValue();
            assertThat(savedSeat.getStatus()).isEqualTo(SeatStatus.BOOKED);
        }

        @Test
        @DisplayName("Should set bookedBy field with userId")
        void shouldSetBookedByField() {
            // Given
            when(seatRepository.findBySeatNumber("A1")).thenReturn(Optional.of(availableSeat));
            when(seatRepository.save(any(Seat.class))).thenReturn(availableSeat);

            ArgumentCaptor<Seat> seatCaptor = ArgumentCaptor.forClass(Seat.class);

            // When
            seatBookingService.bookSeat(validRequest);

            // Then
            verify(seatRepository).save(seatCaptor.capture());
            Seat savedSeat = seatCaptor.getValue();
            assertThat(savedSeat.getBookedBy()).isEqualTo("user123");
        }

        @Test
        @DisplayName("Should call repository save method exactly once")
        void shouldCallSaveOnce() {
            // Given
            when(seatRepository.findBySeatNumber("A1")).thenReturn(Optional.of(availableSeat));
            when(seatRepository.save(any(Seat.class))).thenReturn(availableSeat);

            // When
            seatBookingService.bookSeat(validRequest);

            // Then
            verify(seatRepository, times(1)).save(any(Seat.class));
        }

        @Test
        @DisplayName("Should handle different seat numbers")
        void shouldHandleDifferentSeatNumbers() {
            // Given
            String[] seatNumbers = {"A1", "B10", "Z99", "AA1", "BB20"};

            for (String seatNumber : seatNumbers) {
                Seat seat = Seat.builder()
                        .seatNumber(seatNumber)
                        .status(SeatStatus.AVAILABLE)
                        .build();

                SeatBookingRequest request = new SeatBookingRequest();
                request.setSeatNumber(seatNumber);
                request.setUserId("user123");

                when(seatRepository.findBySeatNumber(seatNumber)).thenReturn(Optional.of(seat));
                when(seatRepository.save(any(Seat.class))).thenReturn(seat);

                // When
                SeatBookingResponse response = seatBookingService.bookSeat(request);

                // Then
                assertThat(response.getSeatNumber()).isEqualTo(seatNumber);
                assertThat(response.getStatus()).isEqualTo("BOOKED");
            }
        }

        @Test
        @DisplayName("Should handle different user IDs")
        void shouldHandleDifferentUserIds() {
            // Given
            String[] userIds = {"user1", "user123", "admin", "test@example.com", "12345"};

            for (String userId : userIds) {
                Seat seat = Seat.builder()
                        .seatNumber("A1")
                        .status(SeatStatus.AVAILABLE)
                        .build();

                SeatBookingRequest request = new SeatBookingRequest();
                request.setSeatNumber("A1");
                request.setUserId(userId);

                when(seatRepository.findBySeatNumber("A1")).thenReturn(Optional.of(seat));
                when(seatRepository.save(any(Seat.class))).thenAnswer(invocation -> invocation.getArgument(0));

                ArgumentCaptor<Seat> seatCaptor = ArgumentCaptor.forClass(Seat.class);

                // When
                seatBookingService.bookSeat(request);

                // Then
                verify(seatRepository, atLeastOnce()).save(seatCaptor.capture());
                Seat savedSeat = seatCaptor.getValue();
                assertThat(savedSeat.getBookedBy()).isEqualTo(userId);
            }
        }
    }

    @Nested
    @DisplayName("Exception Handling Scenarios")
    class ExceptionHandlingTests {

        @Test
        @DisplayName("Should throw SeatNotFoundException when seat does not exist")
        void shouldThrowSeatNotFoundExceptionWhenSeatDoesNotExist() {
            // Given
            when(seatRepository.findBySeatNumber("A1")).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> seatBookingService.bookSeat(validRequest))
                    .isInstanceOf(SeatNotFoundException.class)
                    .hasMessageContaining("Seat Not Found")
                    .hasMessageContaining("A1");

            verify(seatRepository).findBySeatNumber("A1");
            verify(seatRepository, never()).save(any(Seat.class));
        }

        @Test
        @DisplayName("Should throw SeatAlreadyBookedException when seat is already booked")
        void shouldThrowSeatAlreadyBookedExceptionWhenSeatIsBooked() {
            // Given
            when(seatRepository.findBySeatNumber("B1")).thenReturn(Optional.of(bookedSeat));

            SeatBookingRequest request = new SeatBookingRequest();
            request.setSeatNumber("B1");
            request.setUserId("user123");

            // When & Then
            assertThatThrownBy(() -> seatBookingService.bookSeat(request))
                    .isInstanceOf(SeatAlreadyBookedException.class)
                    .hasMessageContaining("already boooked")
                    .hasMessageContaining("B1");

            verify(seatRepository).findBySeatNumber("B1");
            verify(seatRepository, never()).save(any(Seat.class));
        }

        @Test
        @DisplayName("Should not save seat when seat is not found")
        void shouldNotSaveSeatWhenNotFound() {
            // Given
            when(seatRepository.findBySeatNumber("A1")).thenReturn(Optional.empty());

            // When
            try {
                seatBookingService.bookSeat(validRequest);
            } catch (SeatNotFoundException e) {
                // Expected exception
            }

            // Then
            verify(seatRepository, never()).save(any(Seat.class));
        }

        @Test
        @DisplayName("Should not save seat when already booked")
        void shouldNotSaveSeatWhenAlreadyBooked() {
            // Given
            when(seatRepository.findBySeatNumber("B1")).thenReturn(Optional.of(bookedSeat));

            SeatBookingRequest request = new SeatBookingRequest();
            request.setSeatNumber("B1");
            request.setUserId("user123");

            // When
            try {
                seatBookingService.bookSeat(request);
            } catch (SeatAlreadyBookedException e) {
                // Expected exception
            }

            // Then
            verify(seatRepository, never()).save(any(Seat.class));
        }

        @Test
        @DisplayName("Should throw SeatNotFoundException for non-existent seat numbers")
        void shouldThrowExceptionForNonExistentSeats() {
            // Given
            String[] nonExistentSeats = {"X99", "Z100", "INVALID"};

            for (String seatNumber : nonExistentSeats) {
                when(seatRepository.findBySeatNumber(seatNumber)).thenReturn(Optional.empty());

                SeatBookingRequest request = new SeatBookingRequest();
                request.setSeatNumber(seatNumber);
                request.setUserId("user123");

                // When & Then
                assertThatThrownBy(() -> seatBookingService.bookSeat(request))
                        .isInstanceOf(SeatNotFoundException.class)
                        .hasMessageContaining(seatNumber);
            }
        }
    }

    @Nested
    @DisplayName("Transaction and State Management")
    class TransactionTests {

        @Test
        @DisplayName("Should preserve seat ID during booking")
        void shouldPreserveSeatIdDuringBooking() {
            // Given
            when(seatRepository.findBySeatNumber("A1")).thenReturn(Optional.of(availableSeat));
            when(seatRepository.save(any(Seat.class))).thenAnswer(invocation -> invocation.getArgument(0));

            ArgumentCaptor<Seat> seatCaptor = ArgumentCaptor.forClass(Seat.class);

            // When
            seatBookingService.bookSeat(validRequest);

            // Then
            verify(seatRepository).save(seatCaptor.capture());
            Seat savedSeat = seatCaptor.getValue();
            assertThat(savedSeat.getId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("Should preserve seat number during booking")
        void shouldPreserveSeatNumberDuringBooking() {
            // Given
            when(seatRepository.findBySeatNumber("A1")).thenReturn(Optional.of(availableSeat));
            when(seatRepository.save(any(Seat.class))).thenAnswer(invocation -> invocation.getArgument(0));

            ArgumentCaptor<Seat> seatCaptor = ArgumentCaptor.forClass(Seat.class);

            // When
            seatBookingService.bookSeat(validRequest);

            // Then
            verify(seatRepository).save(seatCaptor.capture());
            Seat savedSeat = seatCaptor.getValue();
            assertThat(savedSeat.getSeatNumber()).isEqualTo("A1");
        }

        @Test
        @DisplayName("Should modify only status and bookedBy fields")
        void shouldModifyOnlyStatusAndBookedByFields() {
            // Given
            Seat originalSeat = Seat.builder()
                    .id(5L)
                    .seatNumber("A5")
                    .status(SeatStatus.AVAILABLE)
                    .bookedBy(null)
                    .version(3L)
                    .build();

            when(seatRepository.findBySeatNumber("A5")).thenReturn(Optional.of(originalSeat));
            when(seatRepository.save(any(Seat.class))).thenAnswer(invocation -> invocation.getArgument(0));

            SeatBookingRequest request = new SeatBookingRequest();
            request.setSeatNumber("A5");
            request.setUserId("newUser");

            ArgumentCaptor<Seat> seatCaptor = ArgumentCaptor.forClass(Seat.class);

            // When
            seatBookingService.bookSeat(request);

            // Then
            verify(seatRepository).save(seatCaptor.capture());
            Seat savedSeat = seatCaptor.getValue();

            // Only status and bookedBy should change
            assertThat(savedSeat.getStatus()).isEqualTo(SeatStatus.BOOKED);
            assertThat(savedSeat.getBookedBy()).isEqualTo("newUser");

            // Other fields should remain unchanged
            assertThat(savedSeat.getId()).isEqualTo(5L);
            assertThat(savedSeat.getSeatNumber()).isEqualTo("A5");
            assertThat(savedSeat.getVersion()).isEqualTo(3L);
        }
    }

    @Nested
    @DisplayName("Response Validation")
    class ResponseValidationTests {

        @Test
        @DisplayName("Should return response with correct seat number")
        void shouldReturnResponseWithCorrectSeatNumber() {
            // Given
            when(seatRepository.findBySeatNumber("A1")).thenReturn(Optional.of(availableSeat));
            when(seatRepository.save(any(Seat.class))).thenReturn(availableSeat);

            // When
            SeatBookingResponse response = seatBookingService.bookSeat(validRequest);

            // Then
            assertThat(response.getSeatNumber()).isEqualTo("A1");
        }

        @Test
        @DisplayName("Should return response with BOOKED status")
        void shouldReturnResponseWithBookedStatus() {
            // Given
            when(seatRepository.findBySeatNumber("A1")).thenReturn(Optional.of(availableSeat));
            when(seatRepository.save(any(Seat.class))).thenReturn(availableSeat);

            // When
            SeatBookingResponse response = seatBookingService.bookSeat(validRequest);

            // Then
            assertThat(response.getStatus()).isEqualTo("BOOKED");
        }

        @Test
        @DisplayName("Should return response with success message")
        void shouldReturnResponseWithSuccessMessage() {
            // Given
            when(seatRepository.findBySeatNumber("A1")).thenReturn(Optional.of(availableSeat));
            when(seatRepository.save(any(Seat.class))).thenReturn(availableSeat);

            // When
            SeatBookingResponse response = seatBookingService.bookSeat(validRequest);

            // Then
            assertThat(response.getMessage()).isEqualTo("Seat booked successfully");
        }

        @Test
        @DisplayName("Should return non-null response")
        void shouldReturnNonNullResponse() {
            // Given
            when(seatRepository.findBySeatNumber("A1")).thenReturn(Optional.of(availableSeat));
            when(seatRepository.save(any(Seat.class))).thenReturn(availableSeat);

            // When
            SeatBookingResponse response = seatBookingService.bookSeat(validRequest);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getSeatNumber()).isNotNull();
            assertThat(response.getStatus()).isNotNull();
            assertThat(response.getMessage()).isNotNull();
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCaseTests {

        @Test
        @DisplayName("Should handle seat with existing bookedBy value when available")
        void shouldHandleSeatWithExistingBookedByWhenAvailable() {
            // Given - A seat that was previously booked but is now available
            Seat previouslyBookedSeat = Seat.builder()
                    .id(3L)
                    .seatNumber("C1")
                    .status(SeatStatus.AVAILABLE)
                    .bookedBy("previousUser")  // Has old bookedBy value
                    .version(2L)
                    .build();

            when(seatRepository.findBySeatNumber("C1")).thenReturn(Optional.of(previouslyBookedSeat));
            when(seatRepository.save(any(Seat.class))).thenAnswer(invocation -> invocation.getArgument(0));

            SeatBookingRequest request = new SeatBookingRequest();
            request.setSeatNumber("C1");
            request.setUserId("newUser");

            ArgumentCaptor<Seat> seatCaptor = ArgumentCaptor.forClass(Seat.class);

            // When
            SeatBookingResponse response = seatBookingService.bookSeat(request);

            // Then
            verify(seatRepository).save(seatCaptor.capture());
            Seat savedSeat = seatCaptor.getValue();

            assertThat(savedSeat.getStatus()).isEqualTo(SeatStatus.BOOKED);
            assertThat(savedSeat.getBookedBy()).isEqualTo("newUser");
            assertThat(response.getStatus()).isEqualTo("BOOKED");
        }

        @Test
        @DisplayName("Should handle seat with version number")
        void shouldHandleSeatWithVersion() {
            // Given
            Seat seatWithVersion = Seat.builder()
                    .id(4L)
                    .seatNumber("D1")
                    .status(SeatStatus.AVAILABLE)
                    .version(10L)
                    .build();

            when(seatRepository.findBySeatNumber("D1")).thenReturn(Optional.of(seatWithVersion));
            when(seatRepository.save(any(Seat.class))).thenAnswer(invocation -> invocation.getArgument(0));

            SeatBookingRequest request = new SeatBookingRequest();
            request.setSeatNumber("D1");
            request.setUserId("user123");

            // When
            SeatBookingResponse response = seatBookingService.bookSeat(request);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getStatus()).isEqualTo("BOOKED");
            verify(seatRepository).save(any(Seat.class));
        }
    }

    @Nested
    @DisplayName("Method Interaction Order")
    class MethodInteractionOrderTests {

        @Test
        @DisplayName("Should call findBySeatNumber before save")
        void shouldCallFindBeforeSave() {
            // Given
            when(seatRepository.findBySeatNumber("A1")).thenReturn(Optional.of(availableSeat));
            when(seatRepository.save(any(Seat.class))).thenReturn(availableSeat);

            // When
            seatBookingService.bookSeat(validRequest);

            // Then
            var inOrder = inOrder(seatRepository);
            inOrder.verify(seatRepository).findBySeatNumber("A1");
            inOrder.verify(seatRepository).save(any(Seat.class));
        }

        @Test
        @DisplayName("Should not call save before checking seat status")
        void shouldCheckStatusBeforeSave() {
            // Given
            when(seatRepository.findBySeatNumber("B1")).thenReturn(Optional.of(bookedSeat));

            SeatBookingRequest request = new SeatBookingRequest();
            request.setSeatNumber("B1");
            request.setUserId("user123");

            // When & Then
            assertThatThrownBy(() -> seatBookingService.bookSeat(request))
                    .isInstanceOf(SeatAlreadyBookedException.class);

            verify(seatRepository).findBySeatNumber("B1");
            verify(seatRepository, never()).save(any(Seat.class));
        }
    }
}
