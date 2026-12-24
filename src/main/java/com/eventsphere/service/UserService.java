
package com.eventsphere.service;

import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.eventsphere.dto.RegisterRequest;
import com.eventsphere.entity.Role;
import com.eventsphere.entity.User;
import com.eventsphere.repository.RoleRepository;
import com.eventsphere.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Existing registration functionality
    public User registerUser(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        Role customerRole = roleRepository.findByName("CUSTOMER")
                .orElseThrow(() ->
                    new RuntimeException("CUSTOMER role not found"));

        User user = new User();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setRoles(Set.of(customerRole));

        return userRepository.save(user);
    }

    // Get logged-in user's profile
    @Transactional(readOnly = true)
    public User getUserProfile(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User profile not found"
                    ));
    }

    // Update logged-in user's name and phone number
    @Transactional
    public User updateUserProfile(
            String email,
            String fullName,
            String phoneNumber) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User profile not found"
                    ));

        if (fullName == null || fullName.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Full name cannot be empty"
            );
        }

        user.setFullName(fullName.trim());
        user.setPhoneNumber(
                phoneNumber == null || phoneNumber.isBlank()
                        ? null
                        : phoneNumber.trim()
        );

        return userRepository.save(user);
    }
}
