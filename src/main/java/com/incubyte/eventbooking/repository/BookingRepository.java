package com.incubyte.eventbooking.repository;

import com.incubyte.eventbooking.entity.Booking;
import com.incubyte.eventbooking.enums.BookingStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends MongoRepository<Booking, String> {

    List<Booking> findByUserIdOrderByBookingDateTimeDesc(String userId);

    Optional<Booking> findByIdAndUserId(String id, String userId);

    boolean existsByEventIdAndStatus(String eventId, BookingStatus status);
}