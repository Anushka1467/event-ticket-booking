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

import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final MongoTemplate mongoTemplate;

    public BookingResponse bookEvent(String userId, String eventId, BookingRequest request) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        if (event.getDateTime().isBefore(Instant.now())) {
            throw new BadRequestException("Cannot book tickets for past or ongoing events");
        }

        // Atomic conditional seat reduction to prevent overselling under concurrency
        Query query = new Query(
                Criteria.where("_id").is(eventId)
                        .and("seatsAvailable").gte(request.getTickets())
        );
        Update update = new Update().inc("seatsAvailable", -request.getTickets());
        FindAndModifyOptions options = new FindAndModifyOptions().returnNew(true);

        Event updatedEvent = mongoTemplate.findAndModify(query, update, options, Event.class);

        if (updatedEvent == null) {
            throw new BadRequestException("Event is sold out or requested ticket count exceeds available seats");
        }

        BigDecimal totalPrice = event.getTicketPrice().multiply(BigDecimal.valueOf(request.getTickets()));

        Booking booking = Booking.builder()
                .userId(userId)
                .eventId(eventId)
                .tickets(request.getTickets())
                .totalPrice(totalPrice)
                .bookingDateTime(Instant.now())
                .status(BookingStatus.CONFIRMED)
                .build();

        Booking savedBooking = bookingRepository.save(booking);
        return mapToResponse(savedBooking, event);
    }

    public List<BookingResponse> getUserBookings(String userId) {
        List<Booking> bookings = bookingRepository.findByUserIdOrderByBookingDateTimeDesc(userId);
        return bookings.stream().map(booking -> {
            Event event = eventRepository.findById(booking.getEventId()).orElse(null);
            return mapToResponse(booking, event);
        }).collect(Collectors.toList());
    }

    public BookingResponse cancelBooking(String userId, String bookingId) {
        Booking booking = bookingRepository.findByIdAndUserId(bookingId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found or unauthorized"));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Booking is already cancelled");
        }

        Event event = eventRepository.findById(booking.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Associated event not found"));

        if (event.getDateTime().isBefore(Instant.now())) {
            throw new BadRequestException("Cannot cancel booking after event has started");
        }

        // Restore seats
        event.setSeatsAvailable(event.getSeatsAvailable() + booking.getTickets());
        eventRepository.save(event);

        booking.setStatus(BookingStatus.CANCELLED);
        Booking savedBooking = bookingRepository.save(booking);

        return mapToResponse(savedBooking, event);
    }

    private BookingResponse mapToResponse(Booking booking, Event event) {
        return BookingResponse.builder()
                .id(booking.getId())
                .userId(booking.getUserId())
                .eventId(booking.getEventId())
                .eventName(event != null ? event.getName() : "Unknown Event")
                .eventDateTime(event != null ? event.getDateTime() : null)
                .tickets(booking.getTickets())
                .totalPrice(booking.getTotalPrice())
                .bookingDateTime(booking.getBookingDateTime())
                .status(booking.getStatus())
                .build();
    }
}
