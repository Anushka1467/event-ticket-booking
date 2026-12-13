package com.incubyte.eventbooking.service;

import com.incubyte.eventbooking.dto.booking.BookingRequest;
import com.incubyte.eventbooking.dto.booking.BookingResponse;
import com.incubyte.eventbooking.entity.Booking;
import com.incubyte.eventbooking.entity.Event;
import com.incubyte.eventbooking.enums.BookingStatus;
import com.incubyte.eventbooking.exception.BadRequestException;
import com.incubyte.eventbooking.exception.ResourceNotFoundException;
import com.incubyte.eventbooking.repository.BookingRepository;
import com.incubyte.eventbooking.repository.EventRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private BookingService bookingService;

    private Event event;
    private Booking booking;
    private BookingRequest bookingRequest;

    @BeforeEach
    void setUp() {
        event = Event.builder()
                .id("event123")
                .eventCode("EVT-001")
                .name("Concert")
                .venue("Stadium")
                .category("Music")
                .dateTime(Instant.now().plus(3, ChronoUnit.DAYS))
                .ticketPrice(BigDecimal.valueOf(50.00))
                .seatsAvailable(100)
                .build();

        booking = Booking.builder()
                .id("booking123")
                .userId("user123")
                .eventId("event123")
                .tickets(2)
                .totalPrice(BigDecimal.valueOf(100.00))
                .bookingDateTime(Instant.now())
                .status(BookingStatus.CONFIRMED)
                .build();

        bookingRequest = new BookingRequest();
        bookingRequest.setTickets(2);
    }

    @Test
    void shouldBookEventSuccessfully() {
        when(eventRepository.findById("event123")).thenReturn(Optional.of(event));
        when(mongoTemplate.findAndModify(any(Query.class), any(Update.class), any(FindAndModifyOptions.class), eq(Event.class)))
                .thenReturn(event);
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        BookingResponse response = bookingService.bookEvent("user123", "event123", bookingRequest);

        assertNotNull(response);
        assertEquals(2, response.getTickets());
        assertEquals(BigDecimal.valueOf(100.00), response.getTotalPrice());
        assertEquals(BookingStatus.CONFIRMED, response.getStatus());
        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void shouldRejectBookingForSoldOutEvent() {
        when(eventRepository.findById("event123")).thenReturn(Optional.of(event));
        when(mongoTemplate.findAndModify(any(Query.class), any(Update.class), any(FindAndModifyOptions.class), eq(Event.class)))
                .thenReturn(null);

        assertThrows(BadRequestException.class, () -> {
            bookingService.bookEvent("user123", "event123", bookingRequest);
        });

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldRejectBookingForPastEvent() {
        event.setDateTime(Instant.now().minus(1, ChronoUnit.DAYS));
        when(eventRepository.findById("event123")).thenReturn(Optional.of(event));

        assertThrows(BadRequestException.class, () -> {
            bookingService.bookEvent("user123", "event123", bookingRequest);
        });
    }

    @Test
    void shouldGetUserBookings() {
        when(bookingRepository.findByUserIdOrderByBookingDateTimeDesc("user123"))
                .thenReturn(List.of(booking));
        when(eventRepository.findById("event123")).thenReturn(Optional.of(event));

        List<BookingResponse> bookings = bookingService.getUserBookings("user123");

        assertEquals(1, bookings.size());
        assertEquals("Concert", bookings.get(0).getEventName());
    }

    @Test
    void shouldCancelBookingSuccessfully() {
        when(bookingRepository.findByIdAndUserId("booking123", "user123"))
                .thenReturn(Optional.of(booking));
        when(eventRepository.findById("event123")).thenReturn(Optional.of(event));
        when(eventRepository.save(any(Event.class))).thenReturn(event);
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        BookingResponse response = bookingService.cancelBooking("user123", "booking123");

        assertNotNull(response);
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(102, event.getSeatsAvailable()); // 100 + 2 restored
        verify(eventRepository).save(event);
        verify(bookingRepository).save(booking);
    }

    @Test
    void shouldRejectRepeatedCancellation() {
        booking.setStatus(BookingStatus.CANCELLED);
        when(bookingRepository.findByIdAndUserId("booking123", "user123"))
                .thenReturn(Optional.of(booking));

        assertThrows(BadRequestException.class, () -> {
            bookingService.cancelBooking("user123", "booking123");
        });
    }

    @Test
    void shouldRejectCancellationAfterEventStart() {
        event.setDateTime(Instant.now().minus(1, ChronoUnit.HOURS));
        when(bookingRepository.findByIdAndUserId("booking123", "user123"))
                .thenReturn(Optional.of(booking));
        when(eventRepository.findById("event123")).thenReturn(Optional.of(event));

        assertThrows(BadRequestException.class, () -> {
            bookingService.cancelBooking("user123", "booking123");
        });
    }
}
