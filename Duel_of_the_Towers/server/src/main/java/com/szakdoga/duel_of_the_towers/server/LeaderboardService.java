package com.szakdoga.duel_of_the_towers.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class LeaderboardService {
    @Autowired
    public LeaderboardRepository leaderboardRepository;

    public Leaderboard addEntry(String username, String platform, String difficulty, Long time) {
        Leaderboard entry = new Leaderboard();
        entry.setUsername(username);
        entry.setPlatform(platform);
        entry.setDifficulty(difficulty);
        entry.setTime(time);
        return leaderboardRepository.save(entry);
    }

    public List<Leaderboard> getAllEntries() {
        return leaderboardRepository.findAll();
    }
}
