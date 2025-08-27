package com.szakdoga.duel_of_the_towers.server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserControllerTest {

    private UserController userController;
    private UserRepository userRepository;
    private User user;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        userController = new UserController();
        userController.userRepository = userRepository;
    }

    @Test
    void loginUserReturnsOkStatusWhenLoginIsSuccessful() {
        user = new User();

        user.setUsername("testUser");
        user.setPassword("testPass");
        user.setPlatform("PC");

        User existingUser = new User();
        existingUser.setUsername("testUser");
        existingUser.setPassword(UserController.hashPassword("testPass"));
        existingUser.setPlatform("PC");

        when(userRepository.findByUsername(user.getUsername())).thenReturn(existingUser);

        ResponseEntity<String> response = userController.login(user);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Login successful", response.getBody());
    }

    @Test
    void loginUserReturnsInternalServerErrorWhenLoginFails() {
        user = new User();
        user.setUsername("testUser");
        user.setPassword("testPass");
        user.setPlatform("PC");

        when(userRepository.findByUsername(user.getUsername())).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<String> response = userController.login(user);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Login failed"));
    }

    @Test
    void loginUserReturnsUnauthorizedStatusWhenPasswordDoesntMatch() {
        user = new User();
        user.setUsername("existingUser");
        user.setPassword("newPass");
        user.setPlatform("PC");

        User existingUser = new User();
        existingUser.setUsername("existingUser");
        existingUser.setPassword("oldPass");
        existingUser.setPlatform("PC");

        when(userRepository.findByUsername(user.getUsername())).thenReturn(existingUser);

        ResponseEntity<String> response = userController.login(user);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Invalid credentials or platform", response.getBody());
    }

    @Test
    void registerUserReturnsCreatedStatusWhenRegistrationIsSuccessful() {
        user = new User();
        user.setUsername("newUser");
        user.setPassword("newPass");
        user.setPlatform("PC");

        when(userRepository.findByUsername(user.getUsername())).thenReturn(null);
        when(userRepository.save(user)).thenReturn(user);

        ResponseEntity<String> response = userController.register(user);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("User registered successfully", response.getBody());
    }

    @Test
    void registerUserReturnsConflictStatusWhenUsernameAlreadyExists() {
        user = new User();
        user.setUsername("existingUser");
        user.setPassword("newPass");
        user.setPlatform("PC");

        User existingUser = new User();
        existingUser.setUsername("existingUser");
        existingUser.setPassword("oldPass");
        existingUser.setPlatform("PC");

        when(userRepository.findByUsername(user.getUsername())).thenReturn(existingUser);

        ResponseEntity<String> response = userController.register(user);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Username already exists", response.getBody());
    }

    @Test
    void registerUserReturnsInternalServerErrorWhenRegistrationFails() {
        user = new User();
        user.setUsername("newUser");
        user.setPassword("newPass");
        user.setPlatform("PC");

        when(userRepository.findByUsername(user.getUsername())).thenReturn(null);
        when(userRepository.save(user)).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<String> response = userController.register(user);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Registration failed"));
    }
}
