
package com.eventsphere.dto;

import java.math.BigDecimal;

public class AdminDashboardDTO {

    private long totalUsers;
    private long totalEvents;
    private long totalBookings;
    private long totalConfirmedBookings;
    private long totalTicketsSold;
    private BigDecimal totalRevenue;

    public AdminDashboardDTO(
            long totalUsers,
            long totalEvents,
            long totalBookings,
            long totalConfirmedBookings,
            long totalTicketsSold,
            BigDecimal totalRevenue) {

        this.totalUsers = totalUsers;
        this.totalEvents = totalEvents;
        this.totalBookings = totalBookings;
        this.totalConfirmedBookings = totalConfirmedBookings;
        this.totalTicketsSold = totalTicketsSold;
        this.totalRevenue = totalRevenue;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public long getTotalEvents() {
        return totalEvents;
    }

    public long getTotalBookings() {
        return totalBookings;
    }

    public long getTotalConfirmedBookings() {
        return totalConfirmedBookings;
    }

    public long getTotalTicketsSold() {
        return totalTicketsSold;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
}
