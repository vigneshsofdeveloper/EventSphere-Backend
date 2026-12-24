
package com.eventsphere.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.eventsphere.dto.AdminDashboardDTO;
import com.eventsphere.repository.BookingRepository;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.UserRepository;

@Service
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;

    public AdminDashboardService(
            UserRepository userRepository,
            EventRepository eventRepository,
            BookingRepository bookingRepository) {

        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.bookingRepository = bookingRepository;
    }

    public AdminDashboardDTO getDashboard() {

        long totalUsers = userRepository.count();

        long totalEvents = eventRepository.count();

        long totalBookings = bookingRepository.count();

        Long totalConfirmedBookings =
                bookingRepository.countAllConfirmedBookings();

        Long totalTicketsSold =
                bookingRepository.getAllConfirmedTicketsSold();

        BigDecimal totalRevenue =
                bookingRepository.getAllConfirmedRevenue();

        return new AdminDashboardDTO(
                totalUsers,
                totalEvents,
                totalBookings,
                totalConfirmedBookings != null ? totalConfirmedBookings : 0L,
                totalTicketsSold != null ? totalTicketsSold : 0L,
                totalRevenue != null ? totalRevenue : BigDecimal.ZERO
        );
    }
}
