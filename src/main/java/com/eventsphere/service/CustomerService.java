
package com.eventsphere.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eventsphere.dto.CustomerProfileDTO;
import com.eventsphere.entity.User;
import com.eventsphere.repository.UserRepository;

@Service
public class CustomerService {

    private final UserRepository userRepository;

    public CustomerService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Get the logged-in customer's profile
    public CustomerProfileDTO getProfile(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return convertToDTO(user);
    }

    // Update the logged-in customer's profile
    @Transactional
    public CustomerProfileDTO updateProfile(
            String email,
            CustomerProfileDTO request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getFullName() != null
                && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName());
        }

        user.setPhoneNumber(request.getPhoneNumber());

        User updatedUser = userRepository.save(user);

        return convertToDTO(updatedUser);
    }

    // Convert User entity into CustomerProfileDTO
    private CustomerProfileDTO convertToDTO(User user) {

        return new CustomerProfileDTO(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getCreatedAt()
        );
    }
}
