
package com.eventsphere.dto;

import java.math.BigDecimal;

public class OrganizerDashboardDTO {

    private long totalEvents;
    private long totalBookings;
    private long totalTicketsSold;
    private BigDecimal totalRevenue;

    public OrganizerDashboardDTO(
            long totalEvents,
            long totalBookings,
            long totalTicketsSold,
            BigDecimal totalRevenue) {

        this.totalEvents = totalEvents;
        this.totalBookings = totalBookings;
        this.totalTicketsSold = totalTicketsSold;
        this.totalRevenue = totalRevenue;
    }

    public long getTotalEvents() {
        return totalEvents;
    }

    public long getTotalBookings() {
        return totalBookings;
    }

    public long getTotalTicketsSold() {
        return totalTicketsSold;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }
}
