package com.szakdoga.duel_of_the_towers.server;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {
    @Autowired
    public LeaderboardService leaderboardService;

    @PostMapping("/add")
    public ResponseEntity<String> addEntry(@RequestBody Map<String, String> payload) {
        try {
            String username = payload.get("username");
            String platform = payload.get("platform");
            String difficulty = payload.get("difficulty");
            Long time = Long.valueOf(payload.get("time"));
            leaderboardService.addEntry(username, platform, difficulty, time);
            return ResponseEntity.status(HttpStatus.CREATED).body("Entry added successfully");
        } catch (NumberFormatException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to add entry: " + e.getMessage());
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<Leaderboard>> getAllEntries() {
        try {
            List<Leaderboard> entries = leaderboardService.getAllEntries();
            return ResponseEntity.ok(entries);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
}
