package com.incubyte.eventbooking.entity;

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
@Document(collection = "events")
public class Event {

    @Id
    private String id;

    @Indexed(unique = true)
    private String eventCode;

    private String name;

    private String venue;

    private String category;

    private Instant dateTime;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal ticketPrice;

    private int seatsAvailable;
}