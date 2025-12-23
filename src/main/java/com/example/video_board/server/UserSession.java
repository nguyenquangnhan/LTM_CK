package com.example.video_board.server;

public class UserSession {
    private String userId;
    private String userName;
    private String meetingId;
    private boolean cameraOn = false;
    private boolean micOn = false;
    private long joinTime;

    public UserSession() {
        this.joinTime = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getMeetingId() { return meetingId; }
    public void setMeetingId(String meetingId) { this.meetingId = meetingId; }

    public boolean isCameraOn() { return cameraOn; }
    public void setCameraOn(boolean cameraOn) { this.cameraOn = cameraOn; }

    public boolean isMicOn() { return micOn; }
    public void setMicOn(boolean micOn) { this.micOn = micOn; }

    public long getJoinTime() { return joinTime; }
}