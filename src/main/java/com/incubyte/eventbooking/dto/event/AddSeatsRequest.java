package com.incubyte.eventbooking.dto.event;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class AddSeatsRequest {

    @NotNull(message = "Seat count is required")
    @Min(value = 1, message = "At least one seat must be added")
    private Integer seats;
}