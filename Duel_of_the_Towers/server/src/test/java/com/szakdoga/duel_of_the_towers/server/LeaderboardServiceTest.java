package com.szakdoga.duel_of_the_towers.server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class LeaderboardServiceTest {

    private LeaderboardService leaderboardService;
    private LeaderboardRepository leaderboardRepository;
    private LeaderboardController leaderboardController;

    @BeforeEach
    void setUp() {
        leaderboardRepository = mock(LeaderboardRepository.class);
        leaderboardService = new LeaderboardService();
        leaderboardService.leaderboardRepository = leaderboardRepository;
        leaderboardController = new LeaderboardController();
        leaderboardController.leaderboardService = leaderboardService;
    }

    @Test
    void addEntrySavesAndReturnsWhenDataIsValid() {
        when(leaderboardRepository.save(any(Leaderboard.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Leaderboard result = leaderboardService.addEntry("testUser", "PC", "Hard", 12345L);

        assertNotNull(result);
        assertEquals("testUser", result.getUsername());
        assertEquals("PC", result.getPlatform());
        assertEquals("Hard", result.getDifficulty());
        assertEquals(12345L, result.getTime());
        verify(leaderboardRepository, times(1)).save(any(Leaderboard.class));
    }

    @Test
    void getAllEntriesReturnsAllLeaderboardEntries() {
        Leaderboard mockEntry1 = new Leaderboard();
        mockEntry1.setUsername("user1");
        mockEntry1.setPlatform("PC");
        mockEntry1.setDifficulty("Easy");
        mockEntry1.setTime(1000L);

        Leaderboard mockEntry2 = new Leaderboard();
        mockEntry2.setUsername("user2");
        mockEntry2.setPlatform("Console");
        mockEntry2.setDifficulty("Medium");
        mockEntry2.setTime(2000L);

        List<Leaderboard> mockEntries = List.of(mockEntry1, mockEntry2);
        when(leaderboardRepository.findAll()).thenReturn(mockEntries);

        List<Leaderboard> result = leaderboardService.getAllEntries();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("user1", result.get(0).getUsername());
        assertEquals("user2", result.get(1).getUsername());
        verify(leaderboardRepository, times(1)).findAll();
    }

    @Test
    void getAllEntriesHandlesEmptyList() {
        when(leaderboardRepository.findAll()).thenReturn(List.of());

        List<Leaderboard> result = leaderboardService.getAllEntries();

        assertNotNull(result);
        assertEquals(0, result.size());
        verify(leaderboardRepository, times(1)).findAll();
    }
}
