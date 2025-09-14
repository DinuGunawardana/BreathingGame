package com.example.breathinggame;

public class BreathingSession {

    private int sessionDuration; // Duration of the session in seconds
    private String breathingLevel; // Slow, Moderate, Fast
    private String timestamp; // Timestamp of the session

    // Default constructor for Firebase
    public BreathingSession() {
    }

    // Constructor to initialize a BreathingSession object
    public BreathingSession(int sessionDuration, String breathingLevel, String timestamp) {
        this.sessionDuration = sessionDuration;
        this.breathingLevel = breathingLevel;
        this.timestamp = timestamp;
    }

    // Getter and setter for sessionDuration
    public int getSessionDuration() {
        return sessionDuration;
    }

    public void setSessionDuration(int sessionDuration) {
        this.sessionDuration = sessionDuration;
    }

    // Getter and setter for breathingLevel
    public String getBreathingLevel() {
        return breathingLevel;
    }

    public void setBreathingLevel(String breathingLevel) {
        this.breathingLevel = breathingLevel;
    }

    // Getter and setter for timestamp
    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
