
package com.eventsphere.service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.eventsphere.entity.PasswordResetToken;
import com.eventsphere.entity.User;
import com.eventsphere.repository.PasswordResetTokenRepository;
import com.eventsphere.repository.UserRepository;

@Service
public class PasswordRecoveryService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final int RESET_TOKEN_EXPIRY_MINUTES = 10;
    private static final int RESEND_COOLDOWN_SECONDS = 60;
    private static final int MAX_OTP_ATTEMPTS = 5;

    private static final String GENERIC_RESPONSE =
            "If an account exists with this email, "
            + "a password reset OTP has been sent.";

    private final PasswordResetTokenRepository resetTokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public PasswordRecoveryService(
            PasswordResetTokenRepository resetTokenRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService) {

        this.resetTokenRepository = resetTokenRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    // STEP 1: Generate and send OTP
    public String requestOtp(String email) {

        String normalizedEmail = normalizeEmail(email);

        if (!userRepository.existsByEmail(normalizedEmail)) {
            return GENERIC_RESPONSE;
        }

        LocalDateTime now = LocalDateTime.now();

        PasswordResetToken resetRecord =
                resetTokenRepository.findByEmail(normalizedEmail)
                        .orElseGet(PasswordResetToken::new);

        // Resend cooldown
        if (resetRecord.getLastSentAt() != null
                && now.isBefore(
                    resetRecord.getLastSentAt()
                        .plusSeconds(RESEND_COOLDOWN_SECONDS))) {

            return GENERIC_RESPONSE;
        }

        // Generate a secure six-digit OTP
        String otp = String.format(
                "%06d",
                SECURE_RANDOM.nextInt(1_000_000)
        );

        resetRecord.setEmail(normalizedEmail);
        resetRecord.setOtpHash(passwordEncoder.encode(otp));
        resetRecord.setExpiresAt(
                now.plusMinutes(OTP_EXPIRY_MINUTES)
        );

        resetRecord.setAttempts(0);
        resetRecord.setLastSentAt(now);
        resetRecord.setResetTokenHash(null);
        resetRecord.setResetTokenExpiresAt(null);
        resetRecord.setUsed(false);

        // Save hashed OTP
        resetTokenRepository.save(resetRecord);

        // Send OTP email
        emailService.sendPasswordResetOtp(normalizedEmail, otp);

        return GENERIC_RESPONSE;
    }

    // STEP 2: Verify OTP
    public String verifyOtp(String email, String otp) {

        String normalizedEmail = normalizeEmail(email);

        PasswordResetToken resetRecord =
                resetTokenRepository.findByEmail(normalizedEmail)
                        .orElseThrow(() ->
                            badRequest("Invalid or expired OTP")
                        );

        LocalDateTime now = LocalDateTime.now();

        if (resetRecord.isUsed()
                || resetRecord.getResetTokenHash() != null
                || resetRecord.getOtpHash() == null
                || !now.isBefore(resetRecord.getExpiresAt())
                || resetRecord.getAttempts() >= MAX_OTP_ATTEMPTS) {

            throw badRequest("Invalid or expired OTP");
        }

        // Check OTP
        if (!passwordEncoder.matches(
                otp,
                resetRecord.getOtpHash())) {

            int attempts = resetRecord.getAttempts() + 1;

            resetRecord.setAttempts(attempts);

            if (attempts >= MAX_OTP_ATTEMPTS) {
                resetRecord.setExpiresAt(now);
            }

            resetTokenRepository.save(resetRecord);

            throw badRequest("Invalid or expired OTP");
        }

        // Generate reset authorization token
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);

        String resetToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // Store SHA-256 hash only
        resetRecord.setResetTokenHash(sha256(resetToken));

        resetRecord.setResetTokenExpiresAt(
                now.plusMinutes(RESET_TOKEN_EXPIRY_MINUTES)
        );

        // Expire OTP after successful verification
        resetRecord.setExpiresAt(now);

        resetTokenRepository.save(resetRecord);

        return resetToken;
    }

    // STEP 3: Reset password
    @Transactional
    public String resetPassword(
            String email,
            String resetToken,
            String newPassword) {

        String normalizedEmail = normalizeEmail(email);

        PasswordResetToken resetRecord =
                resetTokenRepository.findByEmail(normalizedEmail)
                        .orElseThrow(() ->
                            badRequest("Invalid or expired reset token")
                        );

        LocalDateTime now = LocalDateTime.now();

        if (resetRecord.isUsed()
                || resetRecord.getResetTokenHash() == null
                || resetRecord.getResetTokenExpiresAt() == null
                || !now.isBefore(
                    resetRecord.getResetTokenExpiresAt())) {

            throw badRequest("Invalid or expired reset token");
        }

        String suppliedTokenHash = sha256(resetToken);

        if (!MessageDigest.isEqual(
                resetRecord.getResetTokenHash().getBytes(
                    java.nio.charset.StandardCharsets.UTF_8),
                suppliedTokenHash.getBytes(
                    java.nio.charset.StandardCharsets.UTF_8))) {

            throw badRequest("Invalid or expired reset token");
        }

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                    badRequest("Unable to reset password")
                );

        // Encode new password using BCrypt
        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);

        // Make reset token single-use
        resetRecord.setUsed(true);
        resetRecord.setResetTokenHash(null);
        resetRecord.setResetTokenExpiresAt(null);

        resetTokenRepository.save(resetRecord);

        return "Password reset successfully. Please log in.";
    }

    // Normalize email
    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw badRequest("Email is required");
        }

        return email.trim().toLowerCase();
    }

    // SHA-256 hash
    private String sha256(String value) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    value.getBytes(
                        java.nio.charset.StandardCharsets.UTF_8
                    )
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable",
                    exception
            );
        }
    }

    private ResponseStatusException badRequest(String message) {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message
        );
    }
}
