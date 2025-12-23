package com.example.video_board.model;

import java.time.LocalDateTime;

public class Meeting {
    private String meetingId;
    private String meetingName;
    private String meetingLink;
    private String meetingCode;
    private String hostId;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer scheduledDuration;
    private boolean isActive;
    private boolean isLocked;
    private int maxParticipants;
    private String password;
    private boolean recordingEnabled;
    private boolean waitingRoomEnabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String status;

    // Constructors
    public Meeting() {}

    public Meeting(String meetingName, String hostId, LocalDateTime startTime) {
        this.meetingName = meetingName;
        this.hostId = hostId;
        this.startTime = startTime;
    }

    // Getters and Setters
    public String getMeetingId() { return meetingId; }
    public void setMeetingId(String meetingId) { this.meetingId = meetingId; }

    public String getMeetingName() { return meetingName; }
    public void setMeetingName(String meetingName) { this.meetingName = meetingName; }

    public String getMeetingLink() { return meetingLink; }
    public void setMeetingLink(String meetingLink) { this.meetingLink = meetingLink; }

    public String getMeetingCode() { return meetingCode; }
    public void setMeetingCode(String meetingCode) { this.meetingCode = meetingCode; }

    public String getHostId() { return hostId; }
    public void setHostId(String hostId) { this.hostId = hostId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public Integer getScheduledDuration() { return scheduledDuration; }
    public void setScheduledDuration(Integer scheduledDuration) { this.scheduledDuration = scheduledDuration; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public boolean isLocked() { return isLocked; }
    public void setLocked(boolean locked) { isLocked = locked; }

    public int getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(int maxParticipants) { this.maxParticipants = maxParticipants; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean isRecordingEnabled() { return recordingEnabled; }
    public void setRecordingEnabled(boolean recordingEnabled) { this.recordingEnabled = recordingEnabled; }

    public boolean isWaitingRoomEnabled() { return waitingRoomEnabled; }
    public void setWaitingRoomEnabled(boolean waitingRoomEnabled) { this.waitingRoomEnabled = waitingRoomEnabled; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}