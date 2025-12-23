package com.example.video_board.dao;

import com.example.video_board.config.DatabaseConfig;
import com.example.video_board.model.Participant;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ParticipantDAO {

    /**
     * Thêm người tham gia vào cuộc họp
     */
    public Participant addParticipant(Participant participant) throws SQLException {
        String sql = "INSERT INTO participants (participant_id, user_id, meeting_id, display_name, " +
                "is_host, is_co_host, is_presenter) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String participantId = UUID.randomUUID().toString();

            stmt.setString(1, participantId);
            stmt.setString(2, participant.getUserId());
            stmt.setString(3, participant.getMeetingId());
            stmt.setString(4, participant.getDisplayName());
            stmt.setBoolean(5, participant.isHost());
            stmt.setBoolean(6, participant.isCoHost());
            stmt.setBoolean(7, participant.isPresenter());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                participant.setParticipantId(participantId);
                return participant;
            }
            return null;
        }
    }

    /**
     * Lấy danh sách người tham gia trong cuộc họp
     */
    public List<Participant> getParticipantsByMeetingId(String meetingId) throws SQLException {
        String sql = "SELECT p.*, u.full_name, u.avatar_url " +
                "FROM participants p " +
                "JOIN users u ON p.user_id = u.user_id " +
                "WHERE p.meeting_id = ? " +
                "ORDER BY p.join_time ASC";

        List<Participant> participants = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, meetingId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                participants.add(mapResultSetToParticipant(rs));
            }
        }
        return participants;
    }

    /**
     * Kiểm tra user đã tham gia cuộc họp chưa
     */
    public Participant findByUserAndMeeting(String userId, String meetingId) throws SQLException {
        String sql = "SELECT p.*, u.full_name, u.avatar_url " +
                "FROM participants p " +
                "JOIN users u ON p.user_id = u.user_id " +
                "WHERE p.user_id = ? AND p.meeting_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, userId);
            stmt.setString(2, meetingId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToParticipant(rs);
            }
            return null;
        }
    }

    /**
     * Cập nhật trạng thái kết nối
     */
    public boolean updateConnectionStatus(String participantId, String status) throws SQLException {
        String sql = "UPDATE participants SET connection_status = ? WHERE participant_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setString(2, participantId);

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Cập nhật trạng thái mute
     */
    public boolean updateMuteStatus(String participantId, boolean isMuted) throws SQLException {
        String sql = "UPDATE participants SET is_muted = ? WHERE participant_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, isMuted);
            stmt.setString(2, participantId);

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Cập nhật trạng thái giơ tay
     */
    public boolean updateHandRaised(String participantId, boolean isRaised) throws SQLException {
        String sql = "UPDATE participants SET is_hand_raised = ? WHERE participant_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, isRaised);
            stmt.setString(2, participantId);

            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Thăng cấp thành co-host
     */
    public boolean promoteToCoHost(String participantId) throws SQLException {
        String sql = "UPDATE participants SET is_co_host = TRUE WHERE participant_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, participantId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Cho phép trình bày
     */
    public boolean makePresenter(String participantId) throws SQLException {
        String sql = "UPDATE participants SET is_presenter = TRUE WHERE participant_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, participantId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Rời khỏi cuộc họp
     */
    public boolean leaveeMeeting(String participantId) throws SQLException {
        String sql = "UPDATE participants SET leave_time = NOW(), " +
                "total_duration = TIMESTAMPDIFF(SECOND, join_time, NOW()) " +
                "WHERE participant_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, participantId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Xóa người tham gia (kick out)
     */
    public boolean removeParticipant(String participantId) throws SQLException {
        String sql = "DELETE FROM participants WHERE participant_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, participantId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Đếm số người tham gia
     */
    public int countParticipants(String meetingId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM participants WHERE meeting_id = ? AND leave_time IS NULL";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, meetingId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    /**
     * Map ResultSet to Participant object
     */
    private Participant mapResultSetToParticipant(ResultSet rs) throws SQLException {
        Participant participant = new Participant();
        participant.setParticipantId(rs.getString("participant_id"));
        participant.setUserId(rs.getString("user_id"));
        participant.setMeetingId(rs.getString("meeting_id"));
        participant.setDisplayName(rs.getString("display_name"));
        participant.setHost(rs.getBoolean("is_host"));
        participant.setCoHost(rs.getBoolean("is_co_host"));
        participant.setPresenter(rs.getBoolean("is_presenter"));
        participant.setMuted(rs.getBoolean("is_muted"));
        participant.setHandRaised(rs.getBoolean("is_hand_raised"));
        participant.setConnectionStatus(rs.getString("connection_status"));
        participant.setTotalDuration(rs.getInt("total_duration"));

        Timestamp joinTime = rs.getTimestamp("join_time");
        if (joinTime != null) participant.setJoinTime(joinTime.toLocalDateTime());

        Timestamp leaveTime = rs.getTimestamp("leave_time");
        if (leaveTime != null) participant.setLeaveTime(leaveTime.toLocalDateTime());

        return participant;
    }
}