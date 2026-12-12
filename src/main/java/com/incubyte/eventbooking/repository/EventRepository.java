 package com.incubyte.eventbooking.repository;

import com.incubyte.eventbooking.entity.Event;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepository extends MongoRepository<Event, String> {

    Optional<Event> findByEventCode(String eventCode);

    boolean existsByEventCode(String eventCode);

    boolean existsByEventCodeAndIdNot(String eventCode, String id);

    List<Event> findByDateTimeAfterOrderByDateTimeAsc(Instant dateTime);
}