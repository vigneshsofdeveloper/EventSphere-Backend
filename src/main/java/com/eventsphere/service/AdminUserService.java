
package com.eventsphere.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.eventsphere.dto.AdminUserDTO;
import com.eventsphere.entity.User;
import com.eventsphere.repository.UserRepository;

@Service
public class AdminUserService {

    private final UserRepository userRepository;

    public AdminUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Get all registered users
    @Transactional(readOnly = true)
    public List<AdminUserDTO> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(AdminUserDTO::new)
                .toList();
    }

    // Activate or deactivate a user
    @Transactional
    public AdminUserDTO updateUserStatus(
            Long userId,
            boolean enabled,
            String adminEmail) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                    ));

        // Prevent admin from disabling their own account
        if (!enabled && user.getEmail().equalsIgnoreCase(adminEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You cannot deactivate your own account"
            );
        }

        // Prevent deactivating the last active administrator
        boolean isAdmin = user.getRoles()
                .stream()
                .anyMatch(role -> "ADMIN".equalsIgnoreCase(role.getName()));

        if (!enabled && user.isEnabled() && isAdmin) {

            long activeAdminCount = userRepository.findAll()
                    .stream()
                    .filter(User::isEnabled)
                    .filter(existingUser ->
                        existingUser.getRoles()
                            .stream()
                            .anyMatch(role ->
                                "ADMIN".equalsIgnoreCase(role.getName())
                            )
                    )
                    .count();

            if (activeAdminCount <= 1) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cannot deactivate the last active administrator"
                );
            }
        }

        user.setEnabled(enabled);

        return new AdminUserDTO(userRepository.save(user));
    }
}
