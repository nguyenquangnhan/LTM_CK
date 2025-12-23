package com.example.video_board.controller;

import com.example.video_board.service.AuthService;
import com.example.video_board.service.WebcamService; // IMPORT MỚI
import com.example.video_board.client.ClientManager;
import com.example.video_board.client.MeetingClient;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.input.MouseEvent;
import javafx.scene.image.ImageView;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.image.Image;

// Microphone imports
import javax.sound.sampled.*;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors; // Có thể xóa nếu không dùng mic
import java.util.concurrent.ScheduledExecutorService; // Có thể xóa nếu không dùng mic
import java.util.concurrent.TimeUnit; // Có thể xóa nếu không dùng mic

public class MeetingRoomController {

    @FXML private Button toggleCameraButton;
    @FXML private Button toggleMicButton;
    @FXML private Button endMeetingButton;
    @FXML private ListView<String> participantListView;
    @FXML private TextArea chatArea;
    @FXML private TextField chatInput;
    @FXML private Button sendChatButton;
    @FXML private Canvas whiteboard;
    @FXML private ColorPicker colorPicker;
    @FXML private Slider brushSizeSlider;
    @FXML private Button clearWhiteboardButton;
    @FXML private Button screenShareButton;
    @FXML private ImageView webcamView;

    // UI Container cho video người khác
    @FXML private FlowPane remoteVideoContainer;

    private AuthService authService = AuthService.getInstance();
    private ClientManager clientManager = ClientManager.getInstance();
    private MeetingClient client;

    private boolean cameraOn = false;
    private boolean micOn = false;
    private boolean screenSharing = false;
    private GraphicsContext gc;

    private ObservableList<String> participants = FXCollections.observableArrayList();
    private String currentMeetingId;

    // Whiteboard drawing variables
    private double lastX, lastY;
    private List<DrawCommand> drawCommands = new ArrayList<>();

    // THÊM MỚI - Webcam Service
    private WebcamService webcamService;

    // Quản lý các ô video của người khác: userId -> ImageView
    private Map<String, ImageView> userVideoViews = new HashMap<>();

    // Microphone variables
    private TargetDataLine microphone;
    private Thread microphoneThread;

    @FXML
    public void initialize() {
        // Initialize whiteboard
        gc = whiteboard.getGraphicsContext2D();
        clearCanvas();

        // Setup whiteboard drawing with sync
        setupWhiteboardDrawingWithSync();
        updateMediaButtons();

        participantListView.setItems(participants);

        // Initialize color picker
        if (colorPicker != null) {
            colorPicker.setValue(Color.BLACK);
        }

        // Initialize brush size
        if (brushSizeSlider != null) {
            brushSizeSlider.setValue(2);
        }
    }

    public void setMeetingId(String meetingId) {
        this.currentMeetingId = meetingId;
        // Bắt đầu kết nối và tham gia phòng
        joinMeetingRoom();
    }

    private void clearCanvas() {
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, whiteboard.getWidth(), whiteboard.getHeight());
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);
    }

    // =====================================================
    // WHITEBOARD SYNC
    // =====================================================

    private void setupWhiteboardDrawingWithSync() {
        whiteboard.setOnMousePressed(this::handleWhiteboardMousePressed);
        whiteboard.setOnMouseDragged(this::handleWhiteboardMouseDragged);
        whiteboard.setOnMouseReleased(this::handleWhiteboardMouseReleased);
    }

    private void handleWhiteboardMousePressed(MouseEvent e) {
        lastX = e.getX();
        lastY = e.getY();

        gc.setStroke(colorPicker.getValue());
        gc.setLineWidth(brushSizeSlider.getValue());
        gc.beginPath();
        gc.moveTo(lastX, lastY);
    }

    private void handleWhiteboardMouseDragged(MouseEvent e) {
        double x = e.getX();
        double y = e.getY();

        // Draw locally
        gc.lineTo(x, y);
        gc.stroke();

        // Send to server for sync
        sendWhiteboardDraw(lastX, lastY, x, y);

        lastX = x;
        lastY = y;
    }

    private void handleWhiteboardMouseReleased(MouseEvent e) {
        gc.closePath();
    }

    private void sendWhiteboardDraw(double x1, double y1, double x2, double y2) {
        if (client == null || !client.isOpen()) {
            // System.err.println("❌ LỖI: Không thể gửi nét vẽ, client chưa kết nối!");
            return;
        }

        try {
            JsonObject data = new JsonObject();
            data.addProperty("action", "draw");
            data.addProperty("x1", x1);
            data.addProperty("y1", y1);
            data.addProperty("x2", x2);
            data.addProperty("y2", y2);
            data.addProperty("color", toHexColor(colorPicker.getValue()));
            data.addProperty("width", brushSizeSlider.getValue());

            client.sendWhiteboardUpdate(data);
        } catch (Exception e) {
            System.err.println("Error sending whiteboard data: " + e.getMessage());
        }
    }

    private String toHexColor(Color color) {
        return String.format("#%02X%02X%02X",
                (int)(color.getRed() * 255),
                (int)(color.getGreen() * 255),
                (int)(color.getBlue() * 255));
    }

    private Color fromHexColor(String hex) {
        return Color.web(hex);
    }

    @FXML
    private void handleClearWhiteboard() {
        clearCanvas();
        drawCommands.clear();

        if (client != null && client.isOpen()) {
            JsonObject data = new JsonObject();
            data.addProperty("action", "clear");
            client.sendWhiteboardUpdate(data);
        }
    }

    // =====================================================
    // WEBSOCKET HANDLERS
    // =====================================================

    private void setupWebSocketHandler() {
        client = clientManager.getClient();

        if (client == null) {
            System.err.println("❌ LỖI: ClientManager trả về client null!");
            appendSystemMessage("❌ Không thể lấy client!");
            return;
        }

        // Gán handler của Controller *hiện tại* cho client
        client.setMessageHandler(this::handleServerMessage);
        System.out.println("✅ Đã gán Message Handler cho Controller này.");
    }

    private void joinMeetingRoom() {
        try {
            System.out.println("🔄 Bắt đầu tiến trình tham gia phòng...");

            // 1. Kết nối (nếu chưa kết nối)
            if (!clientManager.isConnected()) {
                System.out.println("Client chưa kết nối. Đang gọi connect()...");
                boolean connected = clientManager.connect(); // Hàm này block 5 giây

                if (!connected) {
                    System.err.println("❌ Kết nối thất bại sau 5 giây!");
                    com.example.video_board.util.AlertUtil.showError("Không thể kết nối đến server WebSocket. Server có đang chạy không?");
                    return;
                }
                System.out.println("✅ Kết nối WebSocket thành công!");
            }

            // 2. Lấy client và gán handler
            setupWebSocketHandler();

            // 3. Kiểm tra lại client
            if (client == null || !client.isOpen()) {
                System.err.println("❌ LỖI: Client vẫn null hoặc closed sau khi kết nối!");
                return;
            }

            // 4. Gửi tin nhắn tham gia phòng
            client.joinMeeting(
                    currentMeetingId,
                    authService.getCurrentUser().getUserId(),
                    authService.getCurrentUser().getFullName()
            );
            System.out.println("✅ Đã gửi JOIN_MEETING!");
            appendSystemMessage("✅ Đã tham gia phòng. Đang chờ dữ liệu...");

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ Lỗi nghiêm trọng trong joinMeetingRoom: " + e.getMessage());
            com.example.video_board.util.AlertUtil.showError("Không thể kết nối đến server: " + e.getMessage());
        }
    }


    private void handleServerMessage(JsonObject message) {
        String type = message.get("type").getAsString();
        // System.out.println("📝 Type: " + type);

        switch (type) {
            case "USER_JOINED":
                handleUserJoined(message);
                break;
            case "USER_LEFT":
                handleUserLeft(message);
                break;
            case "CHAT_MESSAGE":
                handleChatMessage(message);
                break;
            case "WHITEBOARD_UPDATE":
                handleWhiteboardUpdate(message);
                break;
            case "PARTICIPANT_LIST":
                handleParticipantList(message);
                break;
            case "MEDIA_STATUS_CHANGED":
                handleMediaStatusChanged(message);
                break;
            case "VIDEO_FRAME": // === CASE MỚI CHO VIDEO ===
                handleVideoFrame(message);
                break;
            case "SCREEN_SHARE":
                handleScreenShare(message);
                break;
            case "ERROR":
                handleError(message);
                break;
            default:
                System.out.println("⚠️ Không rõ loại tin nhắn: " + type);
        }
    }

    // =====================================================
    // VIDEO STREAMING HANDLERS (NEW)
    // =====================================================

// Trong file MeetingRoomController.java

    // 1. Sửa hàm xử lý nhận video
    private void handleVideoFrame(JsonObject message) {
        String userId = message.get("userId").getAsString();
        String base64Data = message.get("data").getAsString();

        // === LẤY TÊN TỪ SERVER (Nếu có, ngược lại thì dùng ID tạm) ===
        String userName = message.has("userName") ? message.get("userName").getAsString() : "User " + userId;

        // Chạy trên luồng JavaFX UI
        javafx.application.Platform.runLater(() -> {
            try {
                // Giải mã Base64 -> Image
                byte[] imageBytes = Base64.getDecoder().decode(base64Data);
                Image image = new Image(new ByteArrayInputStream(imageBytes));

                if (userVideoViews.containsKey(userId)) {
                    // Cập nhật ảnh cho view có sẵn
                    userVideoViews.get(userId).setImage(image);
                } else {
                    // Tạo view mới -> TRUYỀN THÊM userName VÀO
                    createRemoteVideoView(userId, userName, image);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    // 2. Sửa hàm tạo giao diện video (Thêm tham số userName)
    private void createRemoteVideoView(String userId, String userName, Image initialImage) {
        VBox container = new VBox();
        container.setStyle("-fx-border-color: #ccc; -fx-background-color: white; -fx-padding: 5; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 3, 0, 0, 1);");
        container.setPrefWidth(160);
        container.setPrefHeight(140);
        container.setAlignment(javafx.geometry.Pos.CENTER);

        ImageView view = new ImageView(initialImage);
        view.setFitWidth(150);
        view.setFitHeight(110);
        view.setPreserveRatio(true);

        // === HIỂN THỊ TÊN ĐẦY ĐỦ ===
        Label nameLabel = new Label(userName);
        nameLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #333;");
        // ============================

        container.getChildren().addAll(view, nameLabel);

        // Thêm vào FlowPane trong giao diện
        remoteVideoContainer.getChildren().add(container);
        // Lưu vào map để cập nhật sau này
        userVideoViews.put(userId, view);
    }

    // =====================================================
    // PARTICIPANT HANDLING
    // =====================================================

    private String formatParticipantString(String userName, boolean camera, boolean mic, String userId) {
        return String.format("%s %s %s [id:%s]",
                userName,
                camera ? "📹" : "🚫",
                mic ? "🎤" : "🔇",
                userId
        );
    }

    private String getUserIdFromParticipantString(String p) {
        if (p == null || !p.contains("[id:")) {
            return null;
        }
        return p.substring(p.indexOf("[id:") + 4, p.length() - 1);
    }

    private String getUserNameFromParticipantString(String p) {
        if (p == null || !p.contains(" [")) {
            return p;
        }
        int iconIndex = p.indexOf(" 🚫") > -1 ? p.indexOf(" 🚫") : p.indexOf(" 📹");
        if (iconIndex == -1) {
            return p.substring(0, p.indexOf(" [id:"));
        }
        return p.substring(0, iconIndex).trim();
    }

    private void handleUserJoined(JsonObject message) {
        String userId = message.get("userId").getAsString();
        String userName = message.get("userName").getAsString();
        appendSystemMessage(userName + " đã tham gia cuộc họp");
        participants.add(formatParticipantString(userName, false, false, userId));
    }

    private void handleUserLeft(JsonObject message) {
        String userId = message.get("userId").getAsString();
        String userName = message.get("userName").getAsString();
        appendSystemMessage(userName + " đã rời khỏi cuộc họp");

        // Xóa khỏi danh sách participants
        participants.removeIf(p -> {
            String id = getUserIdFromParticipantString(p);
            return id != null && id.equals(userId);
        });

        // Xóa ô video của họ (Nếu có)
        javafx.application.Platform.runLater(() -> {
            if (userVideoViews.containsKey(userId)) {
                ImageView view = userVideoViews.get(userId);
                if (view.getParent() != null) {
                    remoteVideoContainer.getChildren().remove(view.getParent());
                }
                userVideoViews.remove(userId);
            }
        });
    }

    private void handleChatMessage(JsonObject message) {
        String senderName = message.get("senderName").getAsString();
        String content = message.get("content").getAsString();
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        chatArea.appendText(String.format("[%s] %s: %s\n", time, senderName, content));
    }

    private void handleWhiteboardUpdate(JsonObject message) {
        JsonObject data = message.getAsJsonObject("data");
        String action = data.get("action").getAsString();

        if ("draw".equals(action)) {
            double x1 = data.get("x1").getAsDouble();
            double y1 = data.get("y1").getAsDouble();
            double x2 = data.get("x2").getAsDouble();
            double y2 = data.get("y2").getAsDouble();
            String colorHex = data.get("color").getAsString();
            double width = data.get("width").getAsDouble();

            gc.setStroke(fromHexColor(colorHex));
            gc.setLineWidth(width);
            gc.strokeLine(x1, y1, x2, y2);

        } else if ("clear".equals(action)) {
            clearCanvas();
            drawCommands.clear();
        }
    }

    private void handleMediaStatusChanged(JsonObject message) {
        String userId = message.get("userId").getAsString();
        boolean cameraOn = message.get("cameraOn").getAsBoolean();
        boolean micOn = message.get("micOn").getAsBoolean();

        for (int i = 0; i < participants.size(); i++) {
            String p = participants.get(i);
            String id = getUserIdFromParticipantString(p);

            if (id != null && id.equals(userId)) {
                String userName = getUserNameFromParticipantString(p);
                String newStatus = formatParticipantString(userName, cameraOn, micOn, userId);
                participants.set(i, newStatus);
                break;
            }
        }
    }

    private void handleScreenShare(JsonObject message) {
        String userName = message.get("userName").getAsString();
        boolean sharing = message.get("sharing").getAsBoolean();
        appendSystemMessage(userName + (sharing ? " đang chia sẻ màn hình" : " đã dừng chia sẻ màn hình"));
    }

    private void handleParticipantList(JsonObject message) {
        participants.clear();
        JsonArray participantArray = message.getAsJsonArray("participants");

        for (int i = 0; i < participantArray.size(); i++) {
            JsonObject participant = participantArray.get(i).getAsJsonObject();
            String userId = participant.get("userId").getAsString();
            String userName = participant.get("userName").getAsString();
            boolean camera = participant.get("cameraOn").getAsBoolean();
            boolean mic = participant.get("micOn").getAsBoolean();

            participants.add(formatParticipantString(userName, camera, mic, userId));
        }
    }

    private void handleError(JsonObject message) {
        String error = message.get("message").getAsString();
        com.example.video_board.util.AlertUtil.showError("Lỗi từ server: " + error);
    }

    // =====================================================
    // CAMERA CONTROL - UPDATED WITH WEBCAM SERVICE
    // =====================================================

    @FXML
    private void handleToggleCamera() {
        cameraOn = !cameraOn;
        updateMediaButtons();

        if (cameraOn) {
            startCamera();
        } else {
            stopCamera();
        }

        if (client != null && client.isOpen()) {
            client.updateMediaControl(cameraOn, micOn);
        }
    }

    private void startCamera() {
        try {
            // Khởi tạo service với ImageView của mình
            webcamService = new WebcamService(webcamView);

            // Đăng ký nhận ảnh để gửi đi server
            webcamService.setFrameListener(base64Data -> {
                if (client != null && client.isOpen()) {
                    client.sendVideoFrame(base64Data);
                }
            });

            webcamService.start();
            System.out.println("✅ Camera started");
            appendSystemMessage("✅ Đã bật camera");

        } catch (Exception e) {
            e.printStackTrace();
            appendSystemMessage("❌ Lỗi khi bật camera: " + e.getMessage());
            cameraOn = false;
            updateMediaButtons();
        }
    }

    private void stopCamera() {
        if (webcamService != null) {
            webcamService.stop();
        }
        if (webcamView != null) {
            webcamView.setImage(null);
        }
        System.out.println("🛑 Camera stopped");
        appendSystemMessage("🛑 Đã tắt camera");
    }

    // =====================================================
    // MICROPHONE CONTROL
    // =====================================================

    @FXML
    private void handleToggleMic() {
        micOn = !micOn;
        updateMediaButtons();

        if (micOn) {
            startMicrophone();
        } else {
            stopMicrophone();
        }

        if (client != null && client.isOpen()) {
            client.updateMediaControl(cameraOn, micOn);
        }
    }

    private void startMicrophone() {
        try {
            AudioFormat format = new AudioFormat(44100, 16, 1, true, true);
            DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);

            if (!AudioSystem.isLineSupported(info)) {
                appendSystemMessage("❌ Microphone không được hỗ trợ!");
                micOn = false;
                updateMediaButtons();
                return;
            }

            microphone = (TargetDataLine) AudioSystem.getLine(info);
            microphone.open(format);
            microphone.start();

            microphoneThread = new Thread(() -> {
                byte[] buffer = new byte[4096];
                while (micOn && microphone != null) {
                    int bytesRead = microphone.read(buffer, 0, buffer.length);
                    // TODO: Process audio
                }
            });
            microphoneThread.start();
            appendSystemMessage("✅ Đã bật micro");

        } catch (Exception e) {
            e.printStackTrace();
            appendSystemMessage("❌ Lỗi khi bật micro: " + e.getMessage());
            micOn = false;
            updateMediaButtons();
        }
    }

    private void stopMicrophone() {
        try {
            micOn = false;
            if (microphone != null) {
                microphone.stop();
                microphone.close();
                microphone = null;
            }
            if (microphoneThread != null) {
                microphoneThread.interrupt();
                microphoneThread = null;
            }
            appendSystemMessage("🛑 Đã tắt micro");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =====================================================
    // OTHER HANDLERS
    // =====================================================

    @FXML
    private void handleSendChat() {
        String message = chatInput.getText().trim();
        if (message.isEmpty()) return;

        if (client != null && client.isOpen()) {
            client.sendChatMessage(message);
            chatInput.clear();
        } else {
            appendSystemMessage("❌ Lỗi: Chưa kết nối, không thể gửi tin nhắn.");
        }
    }

    @FXML
    private void handleScreenShare() {
        screenSharing = !screenSharing;
        screenShareButton.setText(screenSharing ? "🖥️ Dừng chia sẻ" : "🖥️ Chia sẻ màn hình");
        if (client != null && client.isOpen()) {
            client.toggleScreenShare(screenSharing);
        }
    }

    @FXML
    private void handleEndMeeting() {
        if (cameraOn) stopCamera();
        if (micOn) stopMicrophone();

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Rời cuộc họp");
        alert.setHeaderText("Bạn có chắc muốn rời khỏi cuộc họp?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                clientManager.disconnect();
                System.out.println("Đã ngắt kết nối WebSocket.");
                com.example.video_board.util.SceneManager.getInstance().switchScene("dashboard.fxml", "Dashboard");
            }
        });
    }

    private void updateMediaButtons() {
        if (toggleCameraButton != null) {
            toggleCameraButton.setText(cameraOn ? "📹 Camera On" : "📹 Camera Off");
            toggleCameraButton.setStyle(cameraOn ?
                    "-fx-background-color: #4CAF50; -fx-text-fill: white;" :
                    "-fx-background-color: #f44336; -fx-text-fill: white;");
        }

        if (toggleMicButton != null) {
            toggleMicButton.setText(micOn ? "🎤 Mic On" : "🎤 Mic Off");
            toggleMicButton.setStyle(micOn ?
                    "-fx-background-color: #4CAF50; -fx-text-fill: white;" :
                    "-fx-background-color: #f44336; -fx-text-fill: white;");
        }
    }

    private void appendSystemMessage(String message) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        chatArea.appendText(String.format("[%s] 🔔 %s\n", time, message));
    }

    private static class DrawCommand {
        double x1, y1, x2, y2;
        String color;
        double width;
        public DrawCommand(double x1, double y1, double x2, double y2, String color, double width) {
            this.x1 = x1; this.y1 = y1; this.x2 = x2; this.y2 = y2; this.color = color; this.width = width;
        }
    }
}