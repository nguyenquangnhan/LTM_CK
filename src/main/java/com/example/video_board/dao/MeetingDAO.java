package com.example.video_board.dao;
import com.example.video_board.config.DatabaseConfig;
import com.example.video_board.model.Meeting;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
public class MeetingDAO {

    public Meeting createMeeting(Meeting meeting) throws SQLException {
        String sql = "INSERT INTO meetings (meeting_id, meeting_name, meeting_link, meeting_code, " +
                "host_id, description, start_time, max_participants, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'scheduled')";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String meetingId = UUID.randomUUID().toString();
            String meetingCode = generateMeetingCode();
            String meetingLink = "https://meeting.app/join/" + meetingCode;

            stmt.setString(1, meetingId);
            stmt.setString(2, meeting.getMeetingName());
            stmt.setString(3, meetingLink);
            stmt.setString(4, meetingCode);
            stmt.setString(5, meeting.getHostId());
            stmt.setString(6, meeting.getDescription());
            stmt.setTimestamp(7, Timestamp.valueOf(meeting.getStartTime()));
            stmt.setInt(8, meeting.getMaxParticipants() > 0 ? meeting.getMaxParticipants() : 100);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                meeting.setMeetingId(meetingId);
                meeting.setMeetingCode(meetingCode);
                meeting.setMeetingLink(meetingLink);
                return meeting;
            }
            return null;
        }
    }

    public Meeting findByCode(String meetingCode) throws SQLException {
        String sql = "SELECT * FROM meetings WHERE meeting_code = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, meetingCode);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToMeeting(rs);
            }
            return null;
        }
    }

    public List<Meeting> findByHostId(String hostId) throws SQLException {
        String sql = "SELECT * FROM meetings WHERE host_id = ? ORDER BY start_time DESC";
        List<Meeting> meetings = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, hostId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                meetings.add(mapResultSetToMeeting(rs));
            }
        }
        return meetings;
    }

    public boolean updateStatus(String meetingId, String status) throws SQLException {
        String sql = "UPDATE meetings SET status = ?, is_active = ? WHERE meeting_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setBoolean(2, "active".equals(status));
            stmt.setString(3, meetingId);

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean endMeeting(String meetingId) throws SQLException {
        String sql = "UPDATE meetings SET status = 'ended', is_active = FALSE, end_time = NOW() " +
                "WHERE meeting_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, meetingId);
            return stmt.executeUpdate() > 0;
        }
    }

    private String generateMeetingCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder code = new StringBuilder();
        Random random = new Random();

        for (int i = 0; i < 6; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        return code.toString();
    }

    private Meeting mapResultSetToMeeting(ResultSet rs) throws SQLException {
        Meeting meeting = new Meeting();
        meeting.setMeetingId(rs.getString("meeting_id"));
        meeting.setMeetingName(rs.getString("meeting_name"));
        meeting.setMeetingLink(rs.getString("meeting_link"));
        meeting.setMeetingCode(rs.getString("meeting_code"));
        meeting.setHostId(rs.getString("host_id"));
        meeting.setDescription(rs.getString("description"));
        meeting.setActive(rs.getBoolean("is_active"));
        meeting.setLocked(rs.getBoolean("is_locked"));
        meeting.setMaxParticipants(rs.getInt("max_participants"));
        meeting.setPassword(rs.getString("password"));
        meeting.setRecordingEnabled(rs.getBoolean("recording_enabled"));
        meeting.setWaitingRoomEnabled(rs.getBoolean("waiting_room_enabled"));
        meeting.setStatus(rs.getString("status"));

        Timestamp startTime = rs.getTimestamp("start_time");
        if (startTime != null) meeting.setStartTime(startTime.toLocalDateTime());

        Timestamp endTime = rs.getTimestamp("end_time");
        if (endTime != null) meeting.setEndTime(endTime.toLocalDateTime());

        Integer duration = (Integer) rs.getObject("scheduled_duration");
        meeting.setScheduledDuration(duration);

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) meeting.setCreatedAt(createdAt.toLocalDateTime());

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) meeting.setUpdatedAt(updatedAt.toLocalDateTime());

        return meeting;
    }
}