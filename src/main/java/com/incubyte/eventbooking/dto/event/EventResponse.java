package com.incubyte.eventbooking.dto.event;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventResponse {

    private String id;
    private String eventCode;
    private String name;
    private String venue;
    private String category;
    private Instant dateTime;
    private BigDecimal ticketPrice;
    private int seatsAvailable;
}