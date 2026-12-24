
package com.eventsphere.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
    // Native SQL uses TiDB-compatible FOR UPDATE syntax.
    @Query(
        value = "SELECT * FROM tickets WHERE token_hash = :tokenHash FOR UPDATE",
        nativeQuery = true
    )
    Optional<Ticket> findByTokenHashForUpdate(
            @Param("tokenHash") String tokenHash);
}
