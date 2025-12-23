package com.example.video_board.model;
import java.time.LocalDateTime;

/**
 * Lớp Model đại diện cho một người tham gia trong cuộc họp.
 * Tương ứng với bảng 'participants' trong cơ sở dữ liệu.
 */
public class Participant {

    private String participantId;
    private String userId;
    private String meetingId;
    private String displayName;
    private boolean isHost;
    private boolean isCoHost;
    private boolean isPresenter;
    private boolean isMuted;
    private boolean isHandRaised;
    private String connectionStatus;
    private LocalDateTime joinTime;
    private LocalDateTime leaveTime;
    private int totalDuration; // Lưu trữ tổng thời gian tham gia (tính bằng giây)

    // Constructor mặc định (cần thiết cho nhiều framework và thư viện)
    public Participant() {
    }

    // Getters and Setters

    public String getParticipantId() {
        return participantId;
    }

    public void setParticipantId(String participantId) {
        this.participantId = participantId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getMeetingId() {
        return meetingId;
    }

    public void setMeetingId(String meetingId) {
        this.meetingId = meetingId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public boolean isHost() {
        return isHost;
    }

    public void setHost(boolean host) {
        isHost = host;
    }

    public boolean isCoHost() {
        return isCoHost;
    }

    public void setCoHost(boolean coHost) {
        isCoHost = coHost;
    }

    public boolean isPresenter() {
        return isPresenter;
    }

    public void setPresenter(boolean presenter) {
        isPresenter = presenter;
    }

    public boolean isMuted() {
        return isMuted;
    }

    public void setMuted(boolean muted) {
        isMuted = muted;
    }

    public boolean isHandRaised() {
        return isHandRaised;
    }

    public void setHandRaised(boolean handRaised) {
        isHandRaised = handRaised;
    }

    public String getConnectionStatus() {
        return connectionStatus;
    }

    public void setConnectionStatus(String connectionStatus) {
        this.connectionStatus = connectionStatus;
    }

    public LocalDateTime getJoinTime() {
        return joinTime;
    }

    public void setJoinTime(LocalDateTime joinTime) {
        this.joinTime = joinTime;
    }

    public LocalDateTime getLeaveTime() {
        return leaveTime;
    }

    public void setLeaveTime(LocalDateTime leaveTime) {
        this.leaveTime = leaveTime;
    }

    public int getTotalDuration() {
        return totalDuration;
    }

    public void setTotalDuration(int totalDuration) {
        this.totalDuration = totalDuration;
    }

    // (Optional) Phương thức toString() để debug dễ dàng hơn
    @Override
    public String toString() {
        return "Participant{" +
                "participantId='" + participantId + '\'' +
                ", userId='" + userId + '\'' +
                ", meetingId='" + meetingId + '\'' +
                ", displayName='" + displayName + '\'' +
                ", isHost=" + isHost +
                ", isCoHost=" + isCoHost +
                ", isPresenter=" + isPresenter +
                ", isMuted=" + isMuted +
                ", isHandRaised=" + isHandRaised +
                ", connectionStatus='" + connectionStatus + '\'' +
                ", joinTime=" + joinTime +
                ", leaveTime=" + leaveTime +
                ", totalDuration=" + totalDuration +
                '}';
    }
}