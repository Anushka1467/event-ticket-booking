package com.incubyte.eventbooking.dto.booking;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class BookingRequest {

    @NotNull(message = "Ticket count is required")
    @Min(value = 1, message = "At least one ticket must be booked")
    private Integer tickets;
}