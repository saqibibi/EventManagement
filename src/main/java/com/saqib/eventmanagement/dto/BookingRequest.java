package com.saqib.eventmanagement.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BookingRequest {

    @NotNull(message = "Seats are required")
    @Min(value = 1, message = "At least 1 seat must be booked")
    private Integer seats;
}