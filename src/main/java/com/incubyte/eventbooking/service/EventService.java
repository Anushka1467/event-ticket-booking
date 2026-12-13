package com.incubyte.eventbooking.service;

import com.incubyte.eventbooking.dto.event.AddSeatsRequest;
import com.incubyte.eventbooking.dto.event.EventRequest;
import com.incubyte.eventbooking.dto.event.EventResponse;
import com.incubyte.eventbooking.entity.Event;
import com.incubyte.eventbooking.exception.BadRequestException;
import com.incubyte.eventbooking.exception.DuplicateResourceException;
import com.incubyte.eventbooking.exception.ResourceNotFoundException;
import com.incubyte.eventbooking.repository.BookingRepository;
import com.incubyte.eventbooking.repository.EventRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;
    private final MongoTemplate mongoTemplate;

    public List<EventResponse> getUpcomingEvents() {
        return eventRepository.findByDateTimeAfterOrderByDateTimeAsc(Instant.now())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<EventResponse> searchEvents(
            String name,
            String venue,
            String category,
            Instant startDate,
            Instant endDate,
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new BadRequestException("Start date cannot be after end date");
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new BadRequestException("Minimum price cannot be greater than maximum price");
        }

        Query query = new Query();

        if (name != null && !name.isBlank()) {
            query.addCriteria(Criteria.where("name").regex(Pattern.quote(name.trim()), "i"));
        }
        if (venue != null && !venue.isBlank()) {
            query.addCriteria(Criteria.where("venue").regex(Pattern.quote(venue.trim()), "i"));
        }
        if (category != null && !category.isBlank()) {
            query.addCriteria(Criteria.where("category").regex(Pattern.quote(category.trim()), "i"));
        }
        if (startDate != null && endDate != null) {
            query.addCriteria(Criteria.where("dateTime").gte(startDate).lte(endDate));
        } else if (startDate != null) {
            query.addCriteria(Criteria.where("dateTime").gte(startDate));
        } else if (endDate != null) {
            query.addCriteria(Criteria.where("dateTime").lte(endDate));
        }

        if (minPrice != null && maxPrice != null) {
            query.addCriteria(Criteria.where("ticketPrice").gte(minPrice).lte(maxPrice));
        } else if (minPrice != null) {
            query.addCriteria(Criteria.where("ticketPrice").gte(minPrice));
        } else if (maxPrice != null) {
            query.addCriteria(Criteria.where("ticketPrice").lte(maxPrice));
        }

        List<Event> events = mongoTemplate.find(query, Event.class);
        return events.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public EventResponse createEvent(EventRequest request) {
        if (eventRepository.existsByEventCode(request.getEventCode())) {
            throw new DuplicateResourceException("Event code already exists: " + request.getEventCode());
        }

        Event event = Event.builder()
                .eventCode(request.getEventCode().trim())
                .name(request.getName().trim())
                .venue(request.getVenue().trim())
                .category(request.getCategory().trim())
                .dateTime(request.getDateTime())
                .ticketPrice(request.getTicketPrice())
                .seatsAvailable(request.getSeatsAvailable())
                .build();

        Event savedEvent = eventRepository.save(event);
        return mapToResponse(savedEvent);
    }

    public EventResponse updateEvent(String id, EventRequest request) {
        Event existingEvent = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        if (eventRepository.existsByEventCodeAndIdNot(request.getEventCode(), id)) {
            throw new DuplicateResourceException("Event code already exists: " + request.getEventCode());
        }

        existingEvent.setEventCode(request.getEventCode().trim());
        existingEvent.setName(request.getName().trim());
        existingEvent.setVenue(request.getVenue().trim());
        existingEvent.setCategory(request.getCategory().trim());
        existingEvent.setDateTime(request.getDateTime());
        existingEvent.setTicketPrice(request.getTicketPrice());
        existingEvent.setSeatsAvailable(request.getSeatsAvailable());

        Event updatedEvent = eventRepository.save(existingEvent);
        return mapToResponse(updatedEvent);
    }

    public void deleteEvent(String id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        if (bookingRepository.existsByEventIdAndStatus(id, com.incubyte.eventbooking.enums.BookingStatus.CONFIRMED)) {
            throw new BadRequestException("Cannot delete event with existing confirmed bookings");
        }

        eventRepository.delete(event);
    }

    public EventResponse addSeats(String id, AddSeatsRequest request) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        event.setSeatsAvailable(event.getSeatsAvailable() + request.getSeats());
        Event updatedEvent = eventRepository.save(event);
        return mapToResponse(updatedEvent);
    }

    private EventResponse mapToResponse(Event event) {
        return EventResponse.builder()
                .id(event.getId())
                .eventCode(event.getEventCode())
                .name(event.getName())
                .venue(event.getVenue())
                .category(event.getCategory())
                .dateTime(event.getDateTime())
                .ticketPrice(event.getTicketPrice())
                .seatsAvailable(event.getSeatsAvailable())
                .build();
    }
}
