package com.example.video_board.server;

import org.java_websocket.server.WebSocketServer;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.net.InetSocketAddress;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MeetingServer extends WebSocketServer {

    private static final int PORT = 2020;
    private Gson gson = new Gson();

    // Store: WebSocket -> User Session
    private Map<WebSocket, UserSession> sessions = new ConcurrentHashMap<>();

    // Store: Meeting ID -> List of WebSockets
    private Map<String, Set<WebSocket>> meetingRooms = new ConcurrentHashMap<>();

    public MeetingServer(int port) {
        super(new InetSocketAddress(port));
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        System.out.println("New connection: " + conn.getRemoteSocketAddress());
        sessions.put(conn, new UserSession());
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        System.out.println("Connection closed: " + conn.getRemoteSocketAddress());

        UserSession session = sessions.remove(conn);
        if (session != null && session.getMeetingId() != null) {
            leaveMeeting(conn, session.getMeetingId());
        }
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        System.out.println("📩 Received message: " + message); // THÊM DÒNG NÀY

        try {
            JsonObject json = gson.fromJson(message, JsonObject.class);
            String type = json.get("type").getAsString();

            System.out.println("📝 Message type: " + type); // THÊM DÒNG NÀY

            switch (type) {
                case "JOIN_MEETING":
                    System.out.println("👤 User joining..."); // THÊM DÒNG NÀY
                    handleJoinMeeting(conn, json);
                    break;
                case "CHAT_MESSAGE":
                    System.out.println("💬 Chat message..."); // THÊM DÒNG NÀY
                    handleChatMessage(conn, json);
                    break;
                case "VIDEO_FRAME":
                    System.out.println("video .....");
                    handleVideoFrame(conn, json);
                    break;
                case "WHITEBOARD_UPDATE":
                    System.out.println("🎨 Whiteboard update..."); // THÊM DÒNG NÀY
                    handleWhiteboardUpdate(conn, json);
                    break;
                // ... other cases
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendError(conn, "Invalid message format");
        }
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        System.err.println("Error on connection: " + conn.getRemoteSocketAddress());
        ex.printStackTrace();
    }

    @Override
    public void onStart() {
        System.out.println("Meeting Server started on port: " + PORT);
        setConnectionLostTimeout(0);
        setConnectionLostTimeout(100);
    }

    // =====================================================
    // Message Handlers
    // =====================================================
    private void handleVideoFrame(WebSocket conn, JsonObject json) {
        UserSession session = sessions.get(conn);
        String meetingId = session.getMeetingId();

        JsonObject response = new JsonObject();
        response.addProperty("type", "VIDEO_FRAME");
        response.addProperty("userId", session.getUserId());
        // Lấy dữ liệu ảnh từ người gửi, chuyển tiếp cho người nhận
        response.addProperty("data", json.get("data").getAsString());
// === THÊM DÒNG NÀY ===
        response.addProperty("userName", session.getUserName());
        // Quan trọng: exclude = conn (Không gửi lại cho chính người gửi)
        broadcastToMeeting(meetingId, response, conn);
    }
    private void handleJoinMeeting(WebSocket conn, JsonObject json) {
        String meetingId = json.get("meetingId").getAsString();
        String userId = json.get("userId").getAsString();
        String userName = json.get("userName").getAsString();

        UserSession session = sessions.get(conn);
        session.setUserId(userId);
        session.setUserName(userName);
        session.setMeetingId(meetingId);

        // Add to meeting room
        meetingRooms.computeIfAbsent(meetingId, k -> ConcurrentHashMap.newKeySet())
                .add(conn);

        // Notify all participants
        JsonObject response = new JsonObject();
        response.addProperty("type", "USER_JOINED");
        response.addProperty("userId", userId);
        response.addProperty("userName", userName);
        response.addProperty("timestamp", System.currentTimeMillis());

        broadcastToMeeting(meetingId, response, null);

        // Send participant list to new user
        sendParticipantList(conn, meetingId);

        System.out.println("User " + userName + " joined meeting " + meetingId);
    }

    private void handleLeaveMeeting(WebSocket conn, JsonObject json) {
        UserSession session = sessions.get(conn);
        if (session != null && session.getMeetingId() != null) {
            leaveMeeting(conn, session.getMeetingId());
        }
    }

    private void leaveMeeting(WebSocket conn, String meetingId) {
        Set<WebSocket> participants = meetingRooms.get(meetingId);
        if (participants != null) {
            participants.remove(conn);

            UserSession session = sessions.get(conn);
            if (session != null) {
                // Notify others
                JsonObject response = new JsonObject();
                response.addProperty("type", "USER_LEFT");
                response.addProperty("userId", session.getUserId());
                response.addProperty("userName", session.getUserName());
                response.addProperty("timestamp", System.currentTimeMillis());

                broadcastToMeeting(meetingId, response, conn);

                System.out.println("User " + session.getUserName() + " left meeting " + meetingId);
            }

            // Clean up empty rooms
            if (participants.isEmpty()) {
                meetingRooms.remove(meetingId);
            }
        }
    }

    private void handleChatMessage(WebSocket conn, JsonObject json) {
        UserSession session = sessions.get(conn);
        String meetingId = session.getMeetingId();

        JsonObject response = new JsonObject();
        response.addProperty("type", "CHAT_MESSAGE");
        response.addProperty("senderId", session.getUserId());
        response.addProperty("senderName", session.getUserName());
        response.addProperty("content", json.get("content").getAsString());
        response.addProperty("timestamp", System.currentTimeMillis());

        broadcastToMeeting(meetingId, response, null);
    }

    private void handleWhiteboardUpdate(WebSocket conn, JsonObject json) {
        UserSession session = sessions.get(conn);
        String meetingId = session.getMeetingId();

        JsonObject response = new JsonObject();
        response.addProperty("type", "WHITEBOARD_UPDATE");
        response.addProperty("userId", session.getUserId());
        response.add("data", json.get("data"));
        response.addProperty("timestamp", System.currentTimeMillis());

        broadcastToMeeting(meetingId, response, conn);
    }

    private void handleMediaControl(WebSocket conn, JsonObject json) {
        UserSession session = sessions.get(conn);
        String meetingId = session.getMeetingId();

        boolean cameraOn = json.get("cameraOn").getAsBoolean();
        boolean micOn = json.get("micOn").getAsBoolean();

        session.setCameraOn(cameraOn);
        session.setMicOn(micOn);

        JsonObject response = new JsonObject();
        response.addProperty("type", "MEDIA_STATUS_CHANGED");
        response.addProperty("userId", session.getUserId());
        response.addProperty("cameraOn", cameraOn);
        response.addProperty("micOn", micOn);
        response.addProperty("timestamp", System.currentTimeMillis());

        broadcastToMeeting(meetingId, response, null);
    }

    private void handleScreenShare(WebSocket conn, JsonObject json) {
        UserSession session = sessions.get(conn);
        String meetingId = session.getMeetingId();

        boolean sharing = json.get("sharing").getAsBoolean();

        JsonObject response = new JsonObject();
        response.addProperty("type", "SCREEN_SHARE");
        response.addProperty("userId", session.getUserId());
        response.addProperty("userName", session.getUserName());
        response.addProperty("sharing", sharing);
        response.addProperty("timestamp", System.currentTimeMillis());

        broadcastToMeeting(meetingId, response, conn);
    }

    // =====================================================
    // Helper Methods
    // =====================================================

    private void broadcastToMeeting(String meetingId, JsonObject message, WebSocket exclude) {
        Set<WebSocket> participants = meetingRooms.get(meetingId);

        System.out.println("📢 Broadcasting to meeting: " + meetingId); // THÊM DÒNG NÀY
        System.out.println("👥 Number of participants: " + (participants != null ? participants.size() : 0)); // THÊM DÒNG NÀY

        if (participants != null) {
            String json = gson.toJson(message);
            int sent = 0;

            for (WebSocket client : participants) {
                if (client != exclude && client.isOpen()) {
                    client.send(json);
                    sent++;
                }
            }

            System.out.println("✅ Sent to " + sent + " participants"); // THÊM DÒNG NÀY
        } else {
            System.out.println("❌ No participants in meeting!"); // THÊM DÒNG NÀY
        }
    }
    private void sendParticipantList(WebSocket conn, String meetingId) {
        Set<WebSocket> participants = meetingRooms.get(meetingId);
        if (participants != null) {
            List<Map<String, Object>> participantList = new ArrayList<>();

            for (WebSocket client : participants) {
                UserSession session = sessions.get(client);
                if (session != null) {
                    Map<String, Object> participant = new HashMap<>();
                    participant.put("userId", session.getUserId());
                    participant.put("userName", session.getUserName());
                    participant.put("cameraOn", session.isCameraOn());
                    participant.put("micOn", session.isMicOn());
                    participantList.add(participant);
                }
            }

            JsonObject response = new JsonObject();
            response.addProperty("type", "PARTICIPANT_LIST");
            response.add("participants", gson.toJsonTree(participantList));

            conn.send(gson.toJson(response));
        }
    }

    private void sendError(WebSocket conn, String error) {
        JsonObject response = new JsonObject();
        response.addProperty("type", "ERROR");
        response.addProperty("message", error);
        conn.send(gson.toJson(response));
    }

    // =====================================================
    // Main Method
    // =====================================================

    public static void main(String[] args) {
        MeetingServer server = new MeetingServer(PORT);
        server.start();

        System.out.println("Meeting Server is running...");
        System.out.println("Press Ctrl+C to stop.");
    }
}