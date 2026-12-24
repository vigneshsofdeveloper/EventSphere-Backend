
package com.eventsphere.dto;

public class TicketScanResponseDTO {

    private boolean success;
    private String message;
    private Long ticketId;
    private String ticketStatus;
    private String eventTitle;

    public TicketScanResponseDTO() {
    }

    public TicketScanResponseDTO(
            boolean success,
            String message,
            Long ticketId,
            String ticketStatus,
            String eventTitle) {

        this.success = success;
        this.message = message;
        this.ticketId = ticketId;
        this.ticketStatus = ticketStatus;
        this.eventTitle = eventTitle;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public String getTicketStatus() {
        return ticketStatus;
    }

    public String getEventTitle() {
        return eventTitle;
    }
}
