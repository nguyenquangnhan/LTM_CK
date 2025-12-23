package com.example.video_board.client;

import com.google.gson.JsonObject;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.concurrent.TimeUnit;

public class ClientManager {
    private static ClientManager instance;
    private MeetingClient client;
    private static final String SERVER_URL = "ws://localhost:2020";

    private ClientManager() {}

    public static ClientManager getInstance() {
        if (instance == null) {
            instance = new ClientManager();
        }
        return instance;
    }

    public boolean connect() throws URISyntaxException, InterruptedException {
        // Nếu đã kết nối, trả về true luôn
        if (client != null && client.isOpen()) {
            return true;
        }

        // Nếu chưa, tạo và kết nối
        if (client == null || client.isClosed()) {
            client = new MeetingClient(new URI(SERVER_URL));

            // Trả về kết quả (true/false) của việc kết nối
//            return client.connectBlocking();
            return client.connectBlocking(5, TimeUnit.SECONDS);
        }

        // Mặc định trả về false nếu có gì đó không đúng
        return false;
    }

    public void disconnect() {
        if (client != null && client.isOpen()) {
            client.leaveMeeting();
            client.close();
        }
    }

    public MeetingClient getClient() {
        return client;
    }

    public boolean isConnected() {
        return client != null && client.isOpen();
    }
}