package com.example.breathinggame;

public class SessionData {
    private int duration;
    private String level;
    private int inhale_time;
    private int hold_time;
    private int exhale_time;
    private long timestamp;

    // Default constructor required for Firebase
    public SessionData() {}

    // Constructor
    public SessionData(int duration, String level, int inhale_time, int hold_time, int exhale_time, long timestamp) {
        this.duration = duration;
        this.level = level;
        this.inhale_time = inhale_time;
        this.hold_time = hold_time;
        this.exhale_time = exhale_time;
        this.timestamp = timestamp;
    }

    // Getters
    public int getDuration() { return duration; }
    public String getLevel() { return level; }
    public int getInhaleTime() { return inhale_time; }
    public int getHoldTime() { return hold_time; }
    public int getExhaleTime() { return exhale_time; }
    public long getTimestamp() { return timestamp; }
}

