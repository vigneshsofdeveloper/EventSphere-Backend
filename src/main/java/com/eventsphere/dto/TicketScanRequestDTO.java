
package com.eventsphere.dto;

public class TicketScanRequestDTO {

    private String qrToken;

    private Long eventId;

    public TicketScanRequestDTO() {
    }

    public String getQrToken() {
        return qrToken;
    }

    public void setQrToken(String qrToken) {
        this.qrToken = qrToken;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }
}
