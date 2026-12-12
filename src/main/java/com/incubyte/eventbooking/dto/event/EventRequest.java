package com.incubyte.eventbooking.dto.event;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class EventRequest {

    @NotBlank(message = "Event code is required")
    private String eventCode;

    @NotBlank(message = "Event name is required")
    private String name;

    @NotBlank(message = "Venue is required")
    private String venue;

    @NotBlank(message = "Category is required")
    private String category;

    @NotNull(message = "Event date and time are required")
    @Future(message = "Event date must be in the future")
    private Instant dateTime;

    @NotNull(message = "Ticket price is required")
    @DecimalMin(value = "0.0", message = "Ticket price cannot be negative")
    @Digits(integer = 12, fraction = 2)
    private BigDecimal ticketPrice;

    @NotNull(message = "Available seats are required")
    @PositiveOrZero(message = "Available seats cannot be negative")
    private Integer seatsAvailable;
}