package com.example.video_board.model;

import java.time.LocalDateTime;

/**
 * Lớp Model đại diện cho một bảng trắng (Whiteboard).
 * Tương ứng với bảng 'whiteboards' trong cơ sở dữ liệu.
 */
public class Whiteboard {

    private String whiteboardId;
    private String meetingId;
    private String name;
    private String createdBy; // ID của người tạo (user_id hoặc participant_id)
    private String backgroundColor;
    private boolean isActive; // Bảng trắng hiện tại đang được hiển thị
    private boolean isLocked; // Bảng trắng có bị khóa chỉnh sửa không
    private int pageNumber; // Số thứ tự trang (nếu có nhiều bảng trắng)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructor mặc định
    public Whiteboard() {
    }

    // Getters and Setters

    public String getWhiteboardId() {
        return whiteboardId;
    }

    public void setWhiteboardId(String whiteboardId) {
        this.whiteboardId = whiteboardId;
    }

    public String getMeetingId() {
        return meetingId;
    }

    public void setMeetingId(String meetingId) {
        this.meetingId = meetingId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(String backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public boolean isLocked() {
        return isLocked;
    }

    public void setLocked(boolean locked) {
        isLocked = locked;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public void setPageNumber(int pageNumber) {
        this.pageNumber = pageNumber;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Whiteboard{" +
                "whiteboardId='" + whiteboardId + '\'' +
                ", meetingId='" + meetingId + '\'' +
                ", name='" + name + '\'' +
                ", pageNumber=" + pageNumber +
                ", isLocked=" + isLocked +
                ", isActive=" + isActive +
                '}';
    }
}