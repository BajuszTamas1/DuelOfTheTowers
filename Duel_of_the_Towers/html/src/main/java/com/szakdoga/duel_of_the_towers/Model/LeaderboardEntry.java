package com.szakdoga.duel_of_the_towers.Model;

public class LeaderboardEntry {
    private final String username;
    private final int time;
    private final String platform;
    private String difficulty;

    public LeaderboardEntry(String username, int time, String platform, String difficulty) {
        this.username = username;
        this.time = time;
        this.platform = platform;
        this.difficulty = difficulty;
    }

    public String getUsername() {
        return username;
    }

    public int getTime() {
        return time;
    }

    public String getPlatform() {
        return platform;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }
}
