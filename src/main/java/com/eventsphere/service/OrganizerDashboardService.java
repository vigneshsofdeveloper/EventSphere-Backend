
package com.eventsphere.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.eventsphere.dto.OrganizerDashboardDTO;
import com.eventsphere.repository.BookingRepository;
import com.eventsphere.repository.EventRepository;

@Service
public class OrganizerDashboardService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;

    public OrganizerDashboardService(
            BookingRepository bookingRepository,
            EventRepository eventRepository) {

        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
    }

    public OrganizerDashboardDTO getDashboard(String email) {

        long totalEvents =
                eventRepository.countByOrganizerEmail(email);

        Long totalBookings =
                bookingRepository.countConfirmedBookingsByOrganizer(email);

        Long totalTicketsSold =
                bookingRepository.getTotalTicketsSoldByOrganizer(email);

        BigDecimal totalRevenue =
                bookingRepository.getTotalRevenueByOrganizer(email);

        return new OrganizerDashboardDTO(
                totalEvents,
                totalBookings != null ? totalBookings : 0L,
                totalTicketsSold != null ? totalTicketsSold : 0L,
                totalRevenue != null ? totalRevenue : BigDecimal.ZERO
        );
    }
}
