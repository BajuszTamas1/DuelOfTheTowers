package com.szakdoga.duel_of_the_towers;

public class UserSession {
    private static String loggedInUser;
    private static String userPlatform;

    public static String getLoggedInUser() {
        return loggedInUser;
    }

    public static void setLoggedInUser(String username) {
        loggedInUser = username;
    }

    public static void logout() {
        loggedInUser = null;
    }

    public static String getPlatform() {
        return userPlatform;
    }

    public static void setPlatform(String platform) {
        userPlatform = platform;
    }
}
