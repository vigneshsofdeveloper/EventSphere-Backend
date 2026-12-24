
package com.eventsphere.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.eventsphere.entity.Booking;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // ==========================================
    // CUSTOMER BOOKING QUERIES
    // ==========================================

    // Get all bookings belonging to a customer
    List<Booking> findByCustomerEmail(String email);

    // Get booking by ID and customer email
    Optional<Booking> findByIdAndCustomerEmail(
            Long id, String email);

    // ==========================================
    // EVENT BOOKING QUERIES
    // ==========================================

    // Get all bookings for a particular event
    List<Booking> findByEventId(Long eventId);

    // Check whether an event has any bookings
    boolean existsByEvent_Id(Long eventId);

    // ==========================================
    // ORGANIZER BOOKING QUERIES
    // ==========================================

    // Get bookings belonging only to events
    // owned by the specified organizer
    List<Booking> findByEvent_Organizer_Email(String email);

    // Count confirmed bookings for an organizer
    @Query("SELECT COUNT(b) FROM Booking b " +
           "WHERE b.event.organizer.email = :email " +
           "AND b.status = 'CONFIRMED'")
    Long countConfirmedBookingsByOrganizer(
            @Param("email") String email);

    // Get total tickets sold by an organizer
    @Query("SELECT COALESCE(SUM(b.quantity), 0) FROM Booking b " +
           "WHERE b.event.organizer.email = :email " +
           "AND b.status = 'CONFIRMED'")
    Long getTotalTicketsSoldByOrganizer(
            @Param("email") String email);

    // Get total confirmed revenue for an organizer
    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b " +
           "WHERE b.event.organizer.email = :email " +
           "AND b.status = 'CONFIRMED'")
    BigDecimal getTotalRevenueByOrganizer(
            @Param("email") String email);

    // ==========================================
    // EVENT STATISTICS
    // ==========================================

    // Count tickets for a particular booking status
    @Query("SELECT COALESCE(SUM(b.quantity), 0) FROM Booking b " +
           "WHERE b.event.id = :eventId " +
           "AND b.status = :status")
    Long sumBookedTickets(
            @Param("eventId") Long eventId,
            @Param("status") String status);

    // Count pending and confirmed reserved tickets
    @Query("SELECT COALESCE(SUM(b.quantity), 0) FROM Booking b " +
           "WHERE b.event.id = :eventId " +
           "AND b.status IN ('PENDING', 'CONFIRMED')")
    Long sumReservedTickets(
            @Param("eventId") Long eventId);

    // Get confirmed tickets sold for an event
    @Query("SELECT COALESCE(SUM(b.quantity), 0) FROM Booking b " +
           "WHERE b.event.id = :eventId " +
           "AND b.status = 'CONFIRMED'")
    Long getTotalConfirmedTickets(
            @Param("eventId") Long eventId);

    // Get confirmed revenue for an event
    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b " +
           "WHERE b.event.id = :eventId " +
           "AND b.status = 'CONFIRMED'")
    BigDecimal getTotalConfirmedRevenue(
            @Param("eventId") Long eventId);

    // ==========================================
    // ADMIN DASHBOARD QUERIES
    // ==========================================

    // Count all confirmed bookings
    @Query("SELECT COUNT(b) FROM Booking b " +
           "WHERE b.status = 'CONFIRMED'")
    Long countAllConfirmedBookings();

    // Get all confirmed tickets sold
    @Query("SELECT COALESCE(SUM(b.quantity), 0) FROM Booking b " +
           "WHERE b.status = 'CONFIRMED'")
    Long getAllConfirmedTicketsSold();

    // Get total confirmed revenue across all events
    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b " +
           "WHERE b.status = 'CONFIRMED'")
    BigDecimal getAllConfirmedRevenue();

}
