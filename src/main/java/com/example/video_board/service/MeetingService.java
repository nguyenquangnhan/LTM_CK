package com.example.video_board.service;

import com.example.video_board.dao.MeetingDAO;
import com.example.video_board.model.Meeting;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class MeetingService {
    private static MeetingService instance;
    private MeetingDAO meetingDAO = new MeetingDAO();

    private MeetingService() {}

    public static MeetingService getInstance() {
        if (instance == null) {
            instance = new MeetingService();
        }
        return instance;
    }

    public Meeting createMeeting(String meetingName, String hostId, String description,
                                 LocalDateTime startTime, int maxParticipants) throws SQLException {
        Meeting meeting = new Meeting(meetingName, hostId, startTime);
        meeting.setDescription(description);
        meeting.setMaxParticipants(maxParticipants);
        return meetingDAO.createMeeting(meeting);
    }

    public Meeting joinMeeting(String meetingCode) throws SQLException {
        Meeting meeting = meetingDAO.findByCode(meetingCode);
        if (meeting != null) {
            return meeting;
        }
        throw new SQLException("Meeting not found or invalid code");
    }

    public List<Meeting> getMyMeetings(String userId) throws SQLException {
        return meetingDAO.findByHostId(userId);
    }

    public boolean startMeeting(String meetingId) throws SQLException {
        return meetingDAO.updateStatus(meetingId, "active");
    }

    public boolean endMeeting(String meetingId) throws SQLException {
        return meetingDAO.endMeeting(meetingId);
    }
}