
package com.eventsphere.service;

import java.time.format.DateTimeFormatter;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.eventsphere.entity.Booking;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Existing booking confirmation email
    public void sendBookingConfirmation(Booking booking) {

        SimpleMailMessage message = new SimpleMailMessage();

        String customerEmail = booking.getCustomer().getEmail();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a");

        String startDateTime =
                booking.getEvent().getStartDateTime() != null
                ? booking.getEvent().getStartDateTime().format(formatter)
                : "Not specified";

        String endDateTime =
                booking.getEvent().getEndDateTime() != null
                ? booking.getEvent().getEndDateTime().format(formatter)
                : "Not specified";

        message.setTo(customerEmail);
        message.setSubject("EventSphere - Booking Confirmation");

        String emailBody =
                "Hello,\n\n"
                + "Your payment was successful!\n"
                + "Your event booking is now CONFIRMED.\n\n"
                + "Booking Details:\n"
                + "Booking ID: " + booking.getId() + "\n"
                + "Event Name: " + booking.getEvent().getTitle() + "\n"
                + "Event Start: " + startDateTime + "\n"
                + "Event End: " + endDateTime + "\n"
                + "Venue: " + booking.getEvent().getVenue() + "\n"
                + "Tickets: " + booking.getQuantity() + "\n"
                + "Total Amount: Rs. " + booking.getTotalAmount() + "\n"
                + "Booking Status: CONFIRMED\n"
                + "Payment Status: SUCCESS\n\n"
                + "Thank you for booking with EventSphere!\n\n"
                + "See you at the event!\n"
                + "Team EventSphere";

        message.setText(emailBody);

        mailSender.send(message);
    }

    // New password reset OTP email
    public void sendPasswordResetOtp(String email, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);

        message.setSubject(
                "EventSphere - Password Reset OTP"
        );

        String emailBody =
                "Hello,\n\n"
                + "We received a request to reset your EventSphere password.\n\n"
                + "Your password reset OTP is: " + otp + "\n\n"
                + "This OTP is valid for 5 minutes.\n\n"
                + "Please do not share this OTP with anyone.\n\n"
                + "If you did not request a password reset, "
                + "please ignore this email.\n\n"
                + "Thank you,\n"
                + "Team EventSphere";

        message.setText(emailBody);

        mailSender.send(message);
    }
}
