package com.bookingsystem.controllers;

import com.bookingsystem.dtos.SeatBookingRequest;
import com.bookingsystem.dtos.SeatBookingResponse;
import com.bookingsystem.services.SeatBookingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SeatBookingController.class)
class SeatBookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SeatBookingService seatBookingService;

    @Test
    void shouldBookSeatSuccessfully() throws Exception {
        // Given
        SeatBookingRequest request = new SeatBookingRequest();
        request.setSeatNumber("A1");
        request.setUserId("user123");

        SeatBookingResponse expectedResponse = SeatBookingResponse.builder()
                .seatNumber("A1")
                .status("SUCCESS")
                .message("Seat booked successfully")
                .build();

        when(seatBookingService.bookSeat(any(SeatBookingRequest.class)))
                .thenReturn(expectedResponse);

        // When & Then
        mockMvc.perform(post("/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.seatNumber").value("A1"))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.message").value("Seat booked successfully"));

        verify(seatBookingService).bookSeat(any(SeatBookingRequest.class));
    }

    @Test
    void shouldReturnBadRequestWhenSeatNumberIsBlank() throws Exception {
        // Given
        SeatBookingRequest request = new SeatBookingRequest();
        request.setSeatNumber("");
        request.setUserId("user123");

        // When & Then
        mockMvc.perform(post("/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenSeatNumberIsNull() throws Exception {
        // Given
        SeatBookingRequest request = new SeatBookingRequest();
        request.setSeatNumber(null);
        request.setUserId("user123");

        // When & Then
        mockMvc.perform(post("/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenUserIdIsBlank() throws Exception {
        // Given
        SeatBookingRequest request = new SeatBookingRequest();
        request.setSeatNumber("A1");
        request.setUserId("");

        // When & Then
        mockMvc.perform(post("/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenUserIdIsNull() throws Exception {
        // Given
        SeatBookingRequest request = new SeatBookingRequest();
        request.setSeatNumber("A1");
        request.setUserId(null);

        // When & Then
        mockMvc.perform(post("/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenBothFieldsAreNull() throws Exception {
        // Given
        SeatBookingRequest request = new SeatBookingRequest();
        request.setSeatNumber(null);
        request.setUserId(null);

        // When & Then
        mockMvc.perform(post("/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenRequestBodyIsEmpty() throws Exception {
        // When & Then
        mockMvc.perform(post("/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenRequestBodyIsMalformed() throws Exception {
        // When & Then
        mockMvc.perform(post("/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnBadRequestWhenContentTypeIsMissing() throws Exception {
        // Given
        SeatBookingRequest request = new SeatBookingRequest();
        request.setSeatNumber("A1");
        request.setUserId("user123");

        // When & Then
        mockMvc.perform(post("/book")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void shouldHandleDifferentSeatNumberFormats() throws Exception {
        // Given
        String[] seatNumbers = {"A1", "B10", "Z99", "1A", "10B"};

        for (String seatNumber : seatNumbers) {
            SeatBookingRequest request = new SeatBookingRequest();
            request.setSeatNumber(seatNumber);
            request.setUserId("user123");

            SeatBookingResponse expectedResponse = SeatBookingResponse.builder()
                    .seatNumber(seatNumber)
                    .status("SUCCESS")
                    .message("Seat booked successfully")
                    .build();

            when(seatBookingService.bookSeat(any(SeatBookingRequest.class)))
                    .thenReturn(expectedResponse);

            // When & Then
            mockMvc.perform(post("/book")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.seatNumber").value(seatNumber));
        }
    }

    @Test
    void shouldHandleWhitespaceOnlySeatNumber() throws Exception {
        // Given
        SeatBookingRequest request = new SeatBookingRequest();
        request.setSeatNumber("   ");
        request.setUserId("user123");

        // When & Then
        mockMvc.perform(post("/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldHandleWhitespaceOnlyUserId() throws Exception {
        // Given
        SeatBookingRequest request = new SeatBookingRequest();
        request.setSeatNumber("A1");
        request.setUserId("   ");

        // When & Then
        mockMvc.perform(post("/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnResponseWithAllFields() throws Exception {
        // Given
        SeatBookingRequest request = new SeatBookingRequest();
        request.setSeatNumber("A1");
        request.setUserId("user123");

        SeatBookingResponse expectedResponse = SeatBookingResponse.builder()
                .seatNumber("A1")
                .status("SUCCESS")
                .message("Seat booked successfully")
                .build();

        when(seatBookingService.bookSeat(any(SeatBookingRequest.class)))
                .thenReturn(expectedResponse);

        // When & Then
        mockMvc.perform(post("/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.seatNumber").exists())
                .andExpect(jsonPath("$.status").exists())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void shouldHandleServiceReturningNullMessage() throws Exception {
        // Given
        SeatBookingRequest request = new SeatBookingRequest();
        request.setSeatNumber("A1");
        request.setUserId("user123");

        SeatBookingResponse expectedResponse = SeatBookingResponse.builder()
                .seatNumber("A1")
                .status("SUCCESS")
                .message(null)
                .build();

        when(seatBookingService.bookSeat(any(SeatBookingRequest.class)))
                .thenReturn(expectedResponse);

        // When & Then
        mockMvc.perform(post("/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.seatNumber").value("A1"))
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }
}
