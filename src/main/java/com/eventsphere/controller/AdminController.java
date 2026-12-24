
package com.eventsphere.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.server.ResponseStatusException;

import com.eventsphere.dto.AdminDashboardDTO;
import com.eventsphere.dto.AdminUserDTO;
import com.eventsphere.dto.BookingResponseDTO;

import com.eventsphere.entity.Booking;

import com.eventsphere.service.AdminDashboardService;
import com.eventsphere.service.AdminUserService;
import com.eventsphere.service.BookingService;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminDashboardService adminDashboardService;
    private final AdminUserService adminUserService;
    private final BookingService bookingService;

    public AdminController(
            AdminDashboardService adminDashboardService,
            AdminUserService adminUserService,
            BookingService bookingService) {

        this.adminDashboardService = adminDashboardService;
        this.adminUserService = adminUserService;
        this.bookingService = bookingService;
    }

    // ==========================================
    // ADMIN DASHBOARD
    // ==========================================

    // Get admin dashboard statistics
    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardDTO> getAdminDashboard() {

        return ResponseEntity.ok(
                adminDashboardService.getDashboard()
        );
    }

    // ==========================================
    // ADMIN USER MANAGEMENT
    // ==========================================

    // Get all registered users
    @GetMapping("/users")
    public ResponseEntity<List<AdminUserDTO>> getAllUsers() {

        return ResponseEntity.ok(
                adminUserService.getAllUsers()
        );
    }

    // Activate or deactivate a user
    @PutMapping("/users/{userId}/status")
    public ResponseEntity<AdminUserDTO> updateUserStatus(
            @PathVariable Long userId,
            @RequestBody Map<String, Boolean> request,
            Authentication authentication) {

        Boolean enabled = request.get("enabled");

        if (enabled == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Enabled status is required"
            );
        }

        return ResponseEntity.ok(
                adminUserService.updateUserStatus(
                        userId,
                        enabled,
                        authentication.getName()
                )
        );
    }

    // ==========================================
    // ADMIN BOOKING MANAGEMENT
    // ==========================================

    // Get all bookings across all customers
    @GetMapping("/bookings")
    @Transactional(readOnly = true)
    public ResponseEntity<List<BookingResponseDTO>> getAllBookings() {

        List<BookingResponseDTO> bookings =
                bookingService.getAllBookings()
                        .stream()
                        .map(BookingResponseDTO::new)
                        .toList();

        return ResponseEntity.ok(bookings);
    }
}
