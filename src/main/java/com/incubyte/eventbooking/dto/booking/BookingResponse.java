package com.incubyte.eventbooking.dto.booking;

import com.incubyte.eventbooking.enums.BookingStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {

    private String id;
    private String userId;
    private String eventId;
    private String eventName;
    private Instant eventDateTime;
    private int tickets;
    private BigDecimal totalPrice;
    private Instant bookingDateTime;
    private BookingStatus status;
}