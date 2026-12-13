package com.incubyte.eventbooking.service;

import com.incubyte.eventbooking.dto.event.AddSeatsRequest;
import com.incubyte.eventbooking.dto.event.EventRequest;
import com.incubyte.eventbooking.dto.event.EventResponse;
import com.incubyte.eventbooking.entity.Event;
import com.incubyte.eventbooking.enums.BookingStatus;
import com.incubyte.eventbooking.exception.BadRequestException;
import com.incubyte.eventbooking.exception.DuplicateResourceException;
import com.incubyte.eventbooking.exception.ResourceNotFoundException;
import com.incubyte.eventbooking.repository.BookingRepository;
import com.incubyte.eventbooking.repository.EventRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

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
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private EventService eventService;

    private Event event;
    private EventRequest eventRequest;

    @BeforeEach
    void setUp() {
        event = Event.builder()
                .id("event123")
                .eventCode("EVT-001")
                .name("Tech Conference")
                .venue("Auditorium A")
                .category("Technology")
                .dateTime(Instant.now().plus(2, ChronoUnit.DAYS))
                .ticketPrice(BigDecimal.valueOf(100.00))
                .seatsAvailable(50)
                .build();

        eventRequest = new EventRequest();
        eventRequest.setEventCode("EVT-001");
        eventRequest.setName("Tech Conference");
        eventRequest.setVenue("Auditorium A");
        eventRequest.setCategory("Technology");
        eventRequest.setDateTime(Instant.now().plus(2, ChronoUnit.DAYS));
        eventRequest.setTicketPrice(BigDecimal.valueOf(100.00));
        eventRequest.setSeatsAvailable(50);
    }

    @Test
    void shouldCreateEventSuccessfully() {
        when(eventRepository.existsByEventCode(any())).thenReturn(false);
        when(eventRepository.save(any(Event.class))).thenReturn(event);

        EventResponse response = eventService.createEvent(eventRequest);

        assertNotNull(response);
        assertEquals("EVT-001", response.getEventCode());
        assertEquals("Tech Conference", response.getName());
        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void shouldRejectDuplicateEventCodeOnCreation() {
        when(eventRepository.existsByEventCode("EVT-001")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> {
            eventService.createEvent(eventRequest);
        });

        verify(eventRepository, never()).save(any());
    }

    @Test
    void shouldUpdateEventSuccessfully() {
        when(eventRepository.findById("event123")).thenReturn(Optional.of(event));
        when(eventRepository.existsByEventCodeAndIdNot("EVT-001", "event123")).thenReturn(false);
        when(eventRepository.save(any(Event.class))).thenReturn(event);

        EventResponse response = eventService.updateEvent("event123", eventRequest);

        assertNotNull(response);
        assertEquals("EVT-001", response.getEventCode());
        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void shouldThrowResourceNotFoundWhenUpdatingNonexistentEvent() {
        when(eventRepository.findById("nonexistent")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            eventService.updateEvent("nonexistent", eventRequest);
        });
    }

    @Test
    void shouldAddSeatsSuccessfully() {
        when(eventRepository.findById("event123")).thenReturn(Optional.of(event));
        when(eventRepository.save(any(Event.class))).thenReturn(event);

        AddSeatsRequest addSeatsRequest = new AddSeatsRequest();
        addSeatsRequest.setSeats(20);

        EventResponse response = eventService.addSeats("event123", addSeatsRequest);

        assertNotNull(response);
        assertEquals(70, event.getSeatsAvailable());
        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void shouldDeleteEventSuccessfully() {
        when(eventRepository.findById("event123")).thenReturn(Optional.of(event));
        when(bookingRepository.existsByEventIdAndStatus("event123", BookingStatus.CONFIRMED)).thenReturn(false);
        doNothing().when(eventRepository).delete(event);

        assertDoesNotThrow(() -> eventService.deleteEvent("event123"));
        verify(eventRepository).delete(event);
    }

    @Test
    void shouldRejectDeleteEventWithConfirmedBookings() {
        when(eventRepository.findById("event123")).thenReturn(Optional.of(event));
        when(bookingRepository.existsByEventIdAndStatus("event123", BookingStatus.CONFIRMED)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> {
            eventService.deleteEvent("event123");
        });

        verify(eventRepository, never()).delete(any());
    }

    @Test
    void shouldGetUpcomingEvents() {
        when(eventRepository.findByDateTimeAfterOrderByDateTimeAsc(any()))
                .thenReturn(List.of(event));

        List<EventResponse> events = eventService.getUpcomingEvents();

        assertEquals(1, events.size());
        assertEquals("Tech Conference", events.get(0).getName());
    }

    @Test
    void shouldSearchEventsWithFilters() {
        when(mongoTemplate.find(any(Query.class), eq(Event.class)))
                .thenReturn(List.of(event));

        List<EventResponse> events = eventService.searchEvents(
                "Tech", null, null, null, null, null, null
        );

        assertEquals(1, events.size());
    }

    @Test
    void shouldRejectInvalidDateRangeInSearch() {
        Instant now = Instant.now();
        Instant future = now.plus(5, ChronoUnit.DAYS);

        assertThrows(BadRequestException.class, () -> {
            eventService.searchEvents(null, null, null, future, now, null, null);
        });
    }

    @Test
    void shouldRejectInvalidPriceRangeInSearch() {
        assertThrows(BadRequestException.class, () -> {
            eventService.searchEvents(null, null, null, null, null, BigDecimal.valueOf(200), BigDecimal.valueOf(100));
        });
    }
}
