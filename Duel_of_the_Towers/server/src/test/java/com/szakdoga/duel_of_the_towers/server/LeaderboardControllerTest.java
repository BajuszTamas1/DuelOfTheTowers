package com.szakdoga.duel_of_the_towers.server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LeaderboardControllerTest {

    private LeaderboardController leaderboardController;
    private LeaderboardService leaderboardService;

    @BeforeEach
    void setUp() {
        leaderboardService = mock(LeaderboardService.class);
        leaderboardController = new LeaderboardController();
        leaderboardController.leaderboardService = leaderboardService;
    }

    @Test
    void addEntryReturnsCreatedStatusWhenEntryIsValid() {
        Map<String, String> payload = Map.of(
            "username", "testUser",
            "platform", "PC",
            "difficulty", "Hard",
            "time", "12345"
        );

        ResponseEntity<String> response = leaderboardController.addEntry(payload);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Entry added successfully", response.getBody());
    }

    @Test
    void addEntryReturnsInternalServerErrorWhenTimeIsInvalid() {
        Map<String, String> payload = Map.of(
            "username", "testUser",
            "platform", "PC",
            "difficulty", "Hard",
            "time", "invalidTime"
        );

        ResponseEntity<String> response = leaderboardController.addEntry(payload);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().contains("Failed to add entry"));
    }

    @Test
    void getAllEntriesReturnsOkStatusWithEntries() {
        Leaderboard mockEntry1 = new Leaderboard();
        mockEntry1.setUsername("testUser1");
        mockEntry1.setPlatform("PC");
        mockEntry1.setDifficulty("Easy");
        mockEntry1.setTime(1000L);

        Leaderboard mockEntry2 = new Leaderboard();
        mockEntry2.setUsername("testUser2");
        mockEntry2.setPlatform("Console");
        mockEntry2.setDifficulty("Medium");
        mockEntry2.setTime(2000L);

        List<Leaderboard> mockEntries = List.of(mockEntry1, mockEntry2);
        when(leaderboardService.getAllEntries()).thenReturn(mockEntries);

        ResponseEntity<List<Leaderboard>> response = leaderboardController.getAllEntries();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockEntries, response.getBody());
    }

    @Test
    void getAllEntriesReturnsInternalServerErrorWhenExceptionOccurs() {
        when(leaderboardService.getAllEntries()).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<List<Leaderboard>> response = leaderboardController.getAllEntries();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
    }
}
