
package com.eventsphere.dto;

import java.time.LocalDateTime;
import java.util.List;

public class TicketStatusResponseDTO {

    private Long bookingId;
    private int totalTickets;
    private List<TicketInfo> tickets;

    // Persistent booking QR token
    private String qrToken;

    public TicketStatusResponseDTO() {
    }

    public TicketStatusResponseDTO(
            Long bookingId,
            int totalTickets,
            List<TicketInfo> tickets) {

        this.bookingId = bookingId;
        this.totalTickets = totalTickets;
        this.tickets = tickets;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public int getTotalTickets() {
        return totalTickets;
    }

    public void setTotalTickets(int totalTickets) {
        this.totalTickets = totalTickets;
    }

    public List<TicketInfo> getTickets() {
        return tickets;
    }

    public void setTickets(List<TicketInfo> tickets) {
        this.tickets = tickets;
    }

    public String getQrToken() {
        return qrToken;
    }

    public void setQrToken(String qrToken) {
        this.qrToken = qrToken;
    }

    public static class TicketInfo {

        private Long ticketId;
        private String status;
        private LocalDateTime usedAt;

        public TicketInfo() {
        }

        public TicketInfo(
                Long ticketId,
                String status,
                LocalDateTime usedAt) {

            this.ticketId = ticketId;
            this.status = status;
            this.usedAt = usedAt;
        }

        public Long getTicketId() {
            return ticketId;
        }

        public void setTicketId(Long ticketId) {
            this.ticketId = ticketId;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public LocalDateTime getUsedAt() {
            return usedAt;
        }

        public void setUsedAt(LocalDateTime usedAt) {
            this.usedAt = usedAt;
        }
    }
}
