package com.example.hotel.dto.booking;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateBookingRequest {

    @NotBlank(message = "Name must be filled")
    @JsonProperty("customer_name")
    private String customerName;

    @FutureOrPresent(message = "Check In date must be in future")
    @JsonProperty("check_in")
    private LocalDate checkIn;

    @Future(message = "Check Out date must be in future")
    @JsonProperty("check_out")
    private LocalDate checkOut;

    @NotNull(message = "Room must be select")
    @JsonProperty("room_id")
    private Long roomId;

}
