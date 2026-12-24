
package com.eventsphere.dto;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

import com.eventsphere.entity.User;

public class AdminUserDTO {

    private Long id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private boolean enabled;
    private LocalDateTime createdAt;
    private Set<String> roles;

    public AdminUserDTO(User user) {
        this.id = user.getId();
        this.fullName = user.getFullName();
        this.email = user.getEmail();
        this.phoneNumber = user.getPhoneNumber();
        this.enabled = user.isEnabled();
        this.createdAt = user.getCreatedAt();

        this.roles = user.getRoles()
                .stream()
                .map(role -> role.getName())
                .collect(Collectors.toSet());
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Set<String> getRoles() {
        return roles;
    }
}
