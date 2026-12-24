
package com.eventsphere.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;

import com.eventsphere.entity.Event;
import com.eventsphere.entity.User;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    // Find events created by an organizer
    List<Event> findByOrganizer(User organizer);

    // Search events by title
    List<Event> findByTitleContainingIgnoreCase(String title);

    // Find events by category ID
    List<Event> findByCategory_Id(Long categoryId);

    // Count all events created by an organizer
    long countByOrganizerEmail(String email);

    // Lock event while processing a ticket booking
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Event e WHERE e.id = :eventId")
    Optional<Event> findByIdForUpdate(
            @Param("eventId") Long eventId
    );
}
