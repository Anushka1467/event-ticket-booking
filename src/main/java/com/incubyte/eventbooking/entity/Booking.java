package com.incubyte.eventbooking.entity;

import com.incubyte.eventbooking.enums.BookingStatus;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "bookings")
public class Booking {

    @Id
    private String id;

    @Indexed
    private String userId;

    @Indexed
    private String eventId;

    private int tickets;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal totalPrice;

    private Instant bookingDateTime;

    @Builder.Default
    private BookingStatus status = BookingStatus.CONFIRMED;
}