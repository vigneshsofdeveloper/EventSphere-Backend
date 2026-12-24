
package com.eventsphere.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.eventsphere.entity.User;
import com.eventsphere.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Get logged-in user's profile
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getProfile(
            Authentication authentication) {

        User user = userService.getUserProfile(
                authentication.getName()
        );

        Map<String, Object> response = Map.of(
                "fullName", user.getFullName(),
                "email", user.getEmail(),
                "phoneNumber", user.getPhoneNumber() == null
                        ? ""
                        : user.getPhoneNumber()
        );

        return ResponseEntity.ok(response);
    }

    // Update logged-in user's profile
    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(
            @RequestBody Map<String, String> request,
            Authentication authentication) {

        User user = userService.updateUserProfile(
                authentication.getName(),
                request.get("fullName"),
                request.get("phoneNumber")
        );

        Map<String, Object> response = Map.of(
                "message", "Profile updated successfully",
                "fullName", user.getFullName(),
                "email", user.getEmail(),
                "phoneNumber", user.getPhoneNumber() == null
                        ? ""
                        : user.getPhoneNumber()
        );

        return ResponseEntity.ok(response);
    }
}
