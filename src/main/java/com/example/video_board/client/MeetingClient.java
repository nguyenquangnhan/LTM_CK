package com.example.video_board.client;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import javafx.application.Platform;
import java.net.URI;
import java.util.function.Consumer;

public class MeetingClient extends WebSocketClient {

    private Gson gson = new Gson();
    private Consumer<JsonObject> messageHandler;

    public MeetingClient(URI serverUri) {
        super(serverUri);
    }

    @Override
    public void onOpen(ServerHandshake handshakedata) {
        System.out.println("Connected to server");
    }
    // Thêm vào trong class MeetingClient
    public void sendVideoFrame(String base64Data) {
        if (isOpen()) {
            JsonObject json = new JsonObject();
            json.addProperty("type", "VIDEO_FRAME");
            json.addProperty("data", base64Data);
            send(gson.toJson(json));
        }
    }

    @Override
    public void onMessage(String message) {
        try {
            JsonObject json = gson.fromJson(message, JsonObject.class);

            // Handle on JavaFX thread
            if (messageHandler != null) {
                Platform.runLater(() -> messageHandler.accept(json));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        System.out.println("Disconnected from server: " + reason);
    }

    @Override
    public void onError(Exception ex) {
        System.err.println("WebSocket error:");
        ex.printStackTrace();
    }

    // =====================================================
    // Client Actions
    // =====================================================

    public void joinMeeting(String meetingId, String userId, String userName) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "JOIN_MEETING");
        json.addProperty("meetingId", meetingId);
        json.addProperty("userId", userId);
        json.addProperty("userName", userName);
        send(gson.toJson(json));
    }

    public void leaveMeeting() {
        JsonObject json = new JsonObject();
        json.addProperty("type", "LEAVE_MEETING");
        send(gson.toJson(json));
    }

    public void sendChatMessage(String content) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "CHAT_MESSAGE");
        json.addProperty("content", content);
        send(gson.toJson(json));
    }

    public void sendWhiteboardUpdate(JsonObject data) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "WHITEBOARD_UPDATE");
        json.add("data", data);
        send(gson.toJson(json));
    }

    public void updateMediaControl(boolean cameraOn, boolean micOn) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "MEDIA_CONTROL");
        json.addProperty("cameraOn", cameraOn);
        json.addProperty("micOn", micOn);
        send(gson.toJson(json));
    }

    public void toggleScreenShare(boolean sharing) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "SCREEN_SHARE");
        json.addProperty("sharing", sharing);
        send(gson.toJson(json));
    }

    public void setMessageHandler(Consumer<JsonObject> handler) {
        this.messageHandler = handler;
    }
}