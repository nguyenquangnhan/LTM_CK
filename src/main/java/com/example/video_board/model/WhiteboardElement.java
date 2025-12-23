package com.example.video_board.model;

import java.time.LocalDateTime;

/**
 * Lớp Model đại diện cho một phần tử (element) trên Whiteboard.
 * Tương ứng với bảng 'whiteboard_elements' trong cơ sở dữ liệu.
 */
public class WhiteboardElement {

    private String elementId;
    private String whiteboardId;
    private String createdBy; // ID của người tạo (user_id hoặc participant_id)
    private String elementType; // Ví dụ: "path", "text", "image", "rect"
    private String content; // Nội dung (cho text), URL (cho image), hoặc SVG path data (cho path)
    private float positionX;
    private float positionY;
    private float width;
    private float height;
    private float rotation;
    private String color;
    private int strokeWidth;
    private int fontSize;
    private String fontFamily;
    private float opacity;
    private int zIndex; // Thứ tự hiển thị (lớp)
    private boolean isDeleted; // Dành cho soft delete
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructor mặc định
    public WhiteboardElement() {
    }

    // Getters and Setters

    public String getElementId() {
        return elementId;
    }

    public void setElementId(String elementId) {
        this.elementId = elementId;
    }

    public String getWhiteboardId() {
        return whiteboardId;
    }

    public void setWhiteboardId(String whiteboardId) {
        this.whiteboardId = whiteboardId;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getElementType() {
        return elementType;
    }

    public void setElementType(String elementType) {
        this.elementType = elementType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public float getPositionX() {
        return positionX;
    }

    public void setPositionX(float positionX) {
        this.positionX = positionX;
    }

    public float getPositionY() {
        return positionY;
    }

    public void setPositionY(float positionY) {
        this.positionY = positionY;
    }

    public float getWidth() {
        return width;
    }

    public void setWidth(float width) {
        this.width = width;
    }

    public float getHeight() {
        return height;
    }

    public void setHeight(float height) {
        this.height = height;
    }

    public float getRotation() {
        return rotation;
    }

    public void setRotation(float rotation) {
        this.rotation = rotation;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public int getStrokeWidth() {
        return strokeWidth;
    }

    public void setStrokeWidth(int strokeWidth) {
        this.strokeWidth = strokeWidth;
    }

    public int getFontSize() {
        return fontSize;
    }

    public void setFontSize(int fontSize) {
        this.fontSize = fontSize;
    }

    public String getFontFamily() {
        return fontFamily;
    }

    public void setFontFamily(String fontFamily) {
        this.fontFamily = fontFamily;
    }

    public float getOpacity() {
        return opacity;
    }

    public void setOpacity(float opacity) {
        this.opacity = opacity;
    }

    public int getzIndex() {
        return zIndex;
    }

    public void setzIndex(int zIndex) {
        this.zIndex = zIndex;
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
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
        return "WhiteboardElement{" +
                "elementId='" + elementId + '\'' +
                ", whiteboardId='" + whiteboardId + '\'' +
                ", elementType='" + elementType + '\'' +
                ", zIndex=" + zIndex +
                '}';
    }
}