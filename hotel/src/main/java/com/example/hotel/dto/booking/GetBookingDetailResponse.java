package com.example.hotel.dto.booking;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GetBookingDetailResponse {

    @JsonProperty("booking_id")
    private Long bookingId;

    @JsonProperty("check_in")
    private LocalDate checkIn;

    @JsonProperty("check_out")
    private LocalDate checkOut;

    @JsonProperty("customer_name")
    private String customerName;

    @JsonProperty("room_id")
    private Long roomId;

    @JsonProperty("room_name")
    private String roomName;
}
