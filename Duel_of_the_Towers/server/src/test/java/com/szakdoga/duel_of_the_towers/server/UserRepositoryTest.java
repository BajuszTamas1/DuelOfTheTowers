package com.szakdoga.duel_of_the_towers.server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserRepositoryTest {

    private UserRepository userRepository;
    private User user;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        user = new User();
        user.setId(1L);
        user.setUsername("testUser");
        user.setPassword("testPass");
        user.setPlatform("PC");
    }

    @Test
    void findByUsernameReturnsUserWhenUsernameExists() {
        when(userRepository.findByUsername("testUser")).thenReturn(user);

        User result = userRepository.findByUsername("testUser");

        assertNotNull(result);
        assertEquals("testUser", result.getUsername());
        assertEquals(1L, result.getId());
    }

    @Test
    void findByUsernameReturnsNullWhenUsernameDoesNotExist() {
        when(userRepository.findByUsername("nonExistentUser")).thenReturn(null);

        User result = userRepository.findByUsername("nonExistentUser");

        assertNull(result);
    }
}
