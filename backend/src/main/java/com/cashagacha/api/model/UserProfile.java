package com.cashagacha.api.model;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class UserProfile {
    private final String id;
    private final String username;
    private int streakDays;
    private int dailyPullsBase;
    private int adPullsToday;
    private int totalPulls;
    private LocalDate lastPullDate;
    private final Set<String> collectedFigurineIds = new HashSet<>();

    public UserProfile(String id, String username) {
        this.id = id;
        this.username = username;
        this.streakDays = 0;
        this.dailyPullsBase = 3;
        this.adPullsToday = 0;
        this.totalPulls = 0;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public int getStreakDays() { return streakDays; }
    public void setStreakDays(int streakDays) { this.streakDays = streakDays; }
    public int getDailyPullsBase() { return dailyPullsBase; }
    public void setDailyPullsBase(int dailyPullsBase) { this.dailyPullsBase = dailyPullsBase; }
    public int getAdPullsToday() { return adPullsToday; }
    public void setAdPullsToday(int adPullsToday) { this.adPullsToday = adPullsToday; }
    public int getTotalPulls() { return totalPulls; }
    public void setTotalPulls(int totalPulls) { this.totalPulls = totalPulls; }
    public LocalDate getLastPullDate() { return lastPullDate; }
    public void setLastPullDate(LocalDate lastPullDate) { this.lastPullDate = lastPullDate; }
    public Set<String> getCollectedFigurineIds() { return collectedFigurineIds; }
}
