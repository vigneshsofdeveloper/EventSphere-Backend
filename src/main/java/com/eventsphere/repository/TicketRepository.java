
package com.eventsphere.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import com.eventsphere.entity.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByTokenHash(String tokenHash);

    List<Ticket> findByBookingId(Long bookingId);

    boolean existsByBookingId(Long bookingId);

    long countByBookingId(Long bookingId);

    // Find tickets only if the booking belongs to this customer.
    // First ticket contains the encrypted booking QR token.
    @Query("""
            SELECT t
            FROM Ticket t
            JOIN FETCH t.booking b
            JOIN FETCH b.customer c
            WHERE b.id = :bookingId
            AND LOWER(c.email) = LOWER(:email)
            ORDER BY t.id ASC
            """)
    List<Ticket> findCustomerBookingTickets(
            @Param("bookingId") Long bookingId,
            @Param("email") String email);

    // Lock ticket during check-in to prevent duplicate scans.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Ticket t WHERE t.tokenHash = :tokenHash")
    Optional<Ticket> findByTokenHashForUpdate(
            @Param("tokenHash") String tokenHash);
}
