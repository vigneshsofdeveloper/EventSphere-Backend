
package com.eventsphere.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.eventsphere.dto.RegisterRequest;
import com.eventsphere.dto.RegisterResponse;
import com.eventsphere.dto.LoginRequest;
import com.eventsphere.dto.LoginResponse;
import com.eventsphere.dto.ForgotPasswordRequest;
import com.eventsphere.dto.VerifyResetOtpRequest;
import com.eventsphere.dto.ResetPasswordRequest;

import com.eventsphere.entity.User;

import com.eventsphere.service.UserService;
import com.eventsphere.service.AuthService;
import com.eventsphere.service.PasswordRecoveryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;
    private final PasswordRecoveryService passwordRecoveryService;

    public AuthController(
            UserService userService,
            AuthService authService,
            PasswordRecoveryService passwordRecoveryService) {

        this.userService = userService;
        this.authService = authService;
        this.passwordRecoveryService = passwordRecoveryService;
    }

    // USER REGISTRATION
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> registerUser(
            @Valid @RequestBody RegisterRequest request) {

        User user = userService.registerUser(request);

        RegisterResponse response = new RegisterResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // USER LOGIN
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }

    // STEP 1: REQUEST PASSWORD RESET OTP
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        String message = passwordRecoveryService.requestOtp(
                request.getEmail()
        );

        return ResponseEntity.ok(
                Map.of("message", message)
        );
    }

    // STEP 2: VERIFY PASSWORD RESET OTP
    @PostMapping("/verify-reset-otp")
    public ResponseEntity<Map<String, String>> verifyResetOtp(
            @Valid @RequestBody VerifyResetOtpRequest request) {

        String resetToken = passwordRecoveryService.verifyOtp(
                request.getEmail(),
                request.getOtp()
        );

        return ResponseEntity.ok(
                Map.of(
                    "message", "OTP verified successfully",
                    "resetToken", resetToken
                )
        );
    }

    // STEP 3: RESET PASSWORD
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        String message = passwordRecoveryService.resetPassword(
                request.getEmail(),
                request.getResetToken(),
                request.getNewPassword()
        );

        return ResponseEntity.ok(
                Map.of("message", message)
        );
    }
}
