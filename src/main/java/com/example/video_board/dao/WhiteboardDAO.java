package com.example.video_board.dao;

import com.example.video_board.config.DatabaseConfig;
import com.example.video_board.model.Whiteboard;
import com.example.video_board.model.WhiteboardElement;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class WhiteboardDAO {

    /**
     * Tạo whiteboard mới
     */
    public Whiteboard createWhiteboard(Whiteboard whiteboard) throws SQLException {
        String sql = "INSERT INTO whiteboards (whiteboard_id, meeting_id, name, created_by, " +
                "background_color, page_number) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String whiteboardId = UUID.randomUUID().toString();

            stmt.setString(1, whiteboardId);
            stmt.setString(2, whiteboard.getMeetingId());
            stmt.setString(3, whiteboard.getName());
            stmt.setString(4, whiteboard.getCreatedBy());
            stmt.setString(5, whiteboard.getBackgroundColor());
            stmt.setInt(6, whiteboard.getPageNumber());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                whiteboard.setWhiteboardId(whiteboardId);
                return whiteboard;
            }
            return null;
        }
    }

    /**
     * Lấy whiteboard theo meeting ID
     */
    public List<Whiteboard> getWhiteboardsByMeetingId(String meetingId) throws SQLException {
        String sql = "SELECT * FROM whiteboards WHERE meeting_id = ? ORDER BY page_number ASC";

        List<Whiteboard> whiteboards = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, meetingId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                whiteboards.add(mapResultSetToWhiteboard(rs));
            }
        }
        return whiteboards;
    }

    /**
     * Lấy whiteboard theo ID
     */
    public Whiteboard findById(String whiteboardId) throws SQLException {
        String sql = "SELECT * FROM whiteboards WHERE whiteboard_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, whiteboardId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToWhiteboard(rs);
            }
            return null;
        }
    }

    /**
     * Khóa/Mở khóa whiteboard
     */
    public boolean lockWhiteboard(String whiteboardId, boolean isLocked) throws SQLException {
        String sql = "UPDATE whiteboards SET is_locked = ? WHERE whiteboard_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, isLocked);
            stmt.setString(2, whiteboardId);

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Đổi màu nền whiteboard
     */
    public boolean changeBackgroundColor(String whiteboardId, String color) throws SQLException {
        String sql = "UPDATE whiteboards SET background_color = ? WHERE whiteboard_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, color);
            stmt.setString(2, whiteboardId);

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Xóa whiteboard
     */
    public boolean deleteWhiteboard(String whiteboardId) throws SQLException {
        String sql = "DELETE FROM whiteboards WHERE whiteboard_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, whiteboardId);
            return stmt.executeUpdate() > 0;
        }
    }

    // =====================================================
    // WHITEBOARD ELEMENTS
    // =====================================================

    /**
     * Thêm element vào whiteboard
     */
    public WhiteboardElement addElement(WhiteboardElement element) throws SQLException {
        String sql = "INSERT INTO whiteboard_elements (element_id, whiteboard_id, created_by, " +
                "element_type, content, position_x, position_y, width, height, rotation, " +
                "color, stroke_width, font_size, font_family, opacity, z_index) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String elementId = UUID.randomUUID().toString();

            stmt.setString(1, elementId);
            stmt.setString(2, element.getWhiteboardId());
            stmt.setString(3, element.getCreatedBy());
            stmt.setString(4, element.getElementType());
            stmt.setString(5, element.getContent());
            stmt.setFloat(6, element.getPositionX());
            stmt.setFloat(7, element.getPositionY());
            stmt.setFloat(8, element.getWidth());
            stmt.setFloat(9, element.getHeight());
            stmt.setFloat(10, element.getRotation());
            stmt.setString(11, element.getColor());
            stmt.setInt(12, element.getStrokeWidth());
            stmt.setInt(13, element.getFontSize());
            stmt.setString(14, element.getFontFamily());
            stmt.setFloat(15, element.getOpacity());
            stmt.setInt(16, element.getzIndex());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                element.setElementId(elementId);
                return element;
            }
            return null;
        }
    }

    /**
     * Lấy tất cả elements của whiteboard
     */
    public List<WhiteboardElement> getElementsByWhiteboardId(String whiteboardId) throws SQLException {
        String sql = "SELECT * FROM whiteboard_elements " +
                "WHERE whiteboard_id = ? AND is_deleted = FALSE " +
                "ORDER BY z_index ASC";

        List<WhiteboardElement> elements = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, whiteboardId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                elements.add(mapResultSetToWhiteboardElement(rs));
            }
        }
        return elements;
    }

    /**
     * Cập nhật element
     */
    public boolean updateElement(WhiteboardElement element) throws SQLException {
        String sql = "UPDATE whiteboard_elements SET " +
                "content = ?, position_x = ?, position_y = ?, width = ?, height = ?, " +
                "rotation = ?, color = ?, stroke_width = ?, font_size = ?, " +
                "font_family = ?, opacity = ?, z_index = ? " +
                "WHERE element_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, element.getContent());
            stmt.setFloat(2, element.getPositionX());
            stmt.setFloat(3, element.getPositionY());
            stmt.setFloat(4, element.getWidth());
            stmt.setFloat(5, element.getHeight());
            stmt.setFloat(6, element.getRotation());
            stmt.setString(7, element.getColor());
            stmt.setInt(8, element.getStrokeWidth());
            stmt.setInt(9, element.getFontSize());
            stmt.setString(10, element.getFontFamily());
            stmt.setFloat(11, element.getOpacity());
            stmt.setInt(12, element.getzIndex());
            stmt.setString(13, element.getElementId());

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Xóa element (soft delete)
     */
    public boolean deleteElement(String elementId) throws SQLException {
        String sql = "UPDATE whiteboard_elements SET is_deleted = TRUE WHERE element_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, elementId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Xóa tất cả elements của whiteboard
     */
    public boolean clearWhiteboard(String whiteboardId) throws SQLException {
        String sql = "UPDATE whiteboard_elements SET is_deleted = TRUE WHERE whiteboard_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, whiteboardId);
            return stmt.executeUpdate() > 0;
        }
    }

    // =====================================================
    // HELPER METHODS
    // =====================================================

    private Whiteboard mapResultSetToWhiteboard(ResultSet rs) throws SQLException {
        Whiteboard whiteboard = new Whiteboard();
        whiteboard.setWhiteboardId(rs.getString("whiteboard_id"));
        whiteboard.setMeetingId(rs.getString("meeting_id"));
        whiteboard.setName(rs.getString("name"));
        whiteboard.setCreatedBy(rs.getString("created_by"));
        whiteboard.setBackgroundColor(rs.getString("background_color"));
        whiteboard.setActive(rs.getBoolean("is_active"));
        whiteboard.setLocked(rs.getBoolean("is_locked"));
        whiteboard.setPageNumber(rs.getInt("page_number"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) whiteboard.setCreatedAt(createdAt.toLocalDateTime());

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) whiteboard.setUpdatedAt(updatedAt.toLocalDateTime());

        return whiteboard;
    }

    private WhiteboardElement mapResultSetToWhiteboardElement(ResultSet rs) throws SQLException {
        WhiteboardElement element = new WhiteboardElement();
        element.setElementId(rs.getString("element_id"));
        element.setWhiteboardId(rs.getString("whiteboard_id"));
        element.setCreatedBy(rs.getString("created_by"));
        element.setElementType(rs.getString("element_type"));
        element.setContent(rs.getString("content"));
        element.setPositionX(rs.getFloat("position_x"));
        element.setPositionY(rs.getFloat("position_y"));
        element.setWidth(rs.getFloat("width"));
        element.setHeight(rs.getFloat("height"));
        element.setRotation(rs.getFloat("rotation"));
        element.setColor(rs.getString("color"));
        element.setStrokeWidth(rs.getInt("stroke_width"));
        element.setFontSize(rs.getInt("font_size"));
        element.setFontFamily(rs.getString("font_family"));
        element.setOpacity(rs.getFloat("opacity"));
        element.setzIndex(rs.getInt("z_index"));
        element.setDeleted(rs.getBoolean("is_deleted"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) element.setCreatedAt(createdAt.toLocalDateTime());

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) element.setUpdatedAt(updatedAt.toLocalDateTime());

        return element;
    }
}