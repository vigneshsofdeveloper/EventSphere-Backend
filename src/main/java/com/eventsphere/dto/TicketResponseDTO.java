
package com.eventsphere.dto;

public class TicketResponseDTO {

    private Long ticketId;
    private String qrToken;
    private String status;

    public TicketResponseDTO() {
    }

    public TicketResponseDTO(
            Long ticketId,
            String qrToken,
            String status) {

        this.ticketId = ticketId;
        this.qrToken = qrToken;
        this.status = status;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
    }

    public String getQrToken() {
        return qrToken;
    }

    public void setQrToken(String qrToken) {
        this.qrToken = qrToken;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
