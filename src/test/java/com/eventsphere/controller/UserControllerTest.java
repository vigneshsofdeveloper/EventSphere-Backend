
package com.eventsphere.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import com.eventsphere.entity.User;
import com.eventsphere.service.UserService;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private Authentication authentication;

    private User user;

    @BeforeEach
    void setUp() {

        authentication =
                new UsernamePasswordAuthenticationToken(
                        "customer@example.com", null);

        user = new User();
        user.setFullName("Test Customer");
        user.setEmail("customer@example.com");
        user.setPhoneNumber("9876543210");
    }

    // 1. TEST PROFILE SUCCESS

    @Test
    void getProfile_success() {

        when(userService.getUserProfile(
                "customer@example.com"))
                .thenReturn(user);

        ResponseEntity<Map<String, Object>> response =
                userController.getProfile(authentication);

        assertEquals(200, response.getStatusCode().value());

        assertNotNull(response.getBody());
    }

    // 2. TEST PROFILE FULL NAME

    @Test
    void getProfile_fullName() {

        when(userService.getUserProfile(
                "customer@example.com"))
                .thenReturn(user);

        ResponseEntity<Map<String, Object>> response =
                userController.getProfile(authentication);

        assertEquals(
                "Test Customer",
                response.getBody().get("fullName"));
    }

    // 3. TEST PROFILE EMAIL

    @Test
    void getProfile_email() {

        when(userService.getUserProfile(
                "customer@example.com"))
                .thenReturn(user);

        ResponseEntity<Map<String, Object>> response =
                userController.getProfile(authentication);

        assertEquals(
                "customer@example.com",
                response.getBody().get("email"));
    }

    // 4. TEST PROFILE PHONE NUMBER

    @Test
    void getProfile_phoneNumber() {

        when(userService.getUserProfile(
                "customer@example.com"))
                .thenReturn(user);

        ResponseEntity<Map<String, Object>> response =
                userController.getProfile(authentication);

        assertEquals(
                "9876543210",
                response.getBody().get("phoneNumber"));
    }

    // 5. TEST PROFILE RESPONSE SIZE

    @Test
    void getProfile_responseContainsThreeFields() {

        when(userService.getUserProfile(
                "customer@example.com"))
                .thenReturn(user);

        ResponseEntity<Map<String, Object>> response =
                userController.getProfile(authentication);

        assertEquals(3, response.getBody().size());
    }
}
