package com.example.video_board.controller;

import com.example.video_board.client.ClientManager;
import com.example.video_board.service.AuthService;
import com.example.video_board.service.MeetingService;
import com.example.video_board.model.User;
import com.example.video_board.model.Meeting;
import com.example.video_board.util.AlertUtil;
import com.example.video_board.util.SceneManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.stage.Stage;

// === CẦN IMPORT CÁC LỚP NÀY ===
import java.io.IOException;
import java.net.URL;
// =============================

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Button createMeetingButton;
    @FXML private Button joinMeetingButton;
    @FXML private Button logoutButton;
    @FXML private ListView<Meeting> meetingListView;
    @FXML private VBox profileBox;

    private AuthService authService = AuthService.getInstance();
    private MeetingService meetingService = MeetingService.getInstance();
    private ObservableList<Meeting> meetings = FXCollections.observableArrayList();



    private void openMeetingRoom(Meeting meeting) {
        try {
            // Load FXML
            URL fxmlUrl = getClass().getResource("/fxml/meeting-room.fxml");
            if (fxmlUrl == null) {
                AlertUtil.showError("Không tìm thấy file fxml/meeting-room.fxml");
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            // Lấy Controller
            MeetingRoomController controller = loader.getController();

            // **BƯỚC QUAN TRỌNG NHẤT: TRUYỀN DỮ LIỆU**
            controller.setMeetingId(meeting.getMeetingId());

            // Lấy Stage hiện tại từ SceneManager và hiển thị
            Stage stage = SceneManager.getInstance().getPrimaryStage();

            Scene scene = new Scene(root);
            stage.setScene(scene);

            // === THAY ĐỔI Ở ĐÂY ===
            // LỖI CŨ:
            // stage.setTitle("Cuộc họp: " + meeting.getMeetingName());

            // SỬA LỖI (Theo yêu cầu của bạn):
            // Lấy cả tên phòng và mã phòng
            String windowTitle = String.format("%s - Mã: %s",
                    meeting.getMeetingName(),
                    meeting.getMeetingCode());
            stage.setTitle(windowTitle);
            // ======================

        } catch (IOException e) {
            e.printStackTrace();
            com.example.video_board.util.AlertUtil.showError("Không thể vào phòng họp (Lỗi IO): " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            com.example.video_board.util.AlertUtil.showError("Không thể vào phòng họp (Lỗi chung): " + e.getMessage());
        }
    }

    @FXML
    public void initialize() {
        User currentUser = authService.getCurrentUser();
        if (currentUser != null) {
            welcomeLabel.setText("Xin chào, " + currentUser.getFullName() + "!");
            loadMyMeetings();
        }

        // Custom cell factory for meeting list
        meetingListView.setCellFactory(param -> new ListCell<Meeting>() {
            @Override
            protected void updateItem(Meeting meeting, boolean empty) {
                super.updateItem(meeting, empty);
                if (empty || meeting == null) {
                    setText(null);
                } else {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                    String text = String.format("%s\nMã: %s | Thời gian: %s | Trạng thái: %s",
                            meeting.getMeetingName(),
                            meeting.getMeetingCode(),
                            meeting.getStartTime().format(formatter),
                            meeting.getStatus().toUpperCase());
                    setText(text);
                }
            }
        });

        // === SỬA LỖI (Thêm listener cho ListView) ===
        // Thêm sự kiện click (hoặc double-click) để gọi openMeetingRoom
        meetingListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) { // Kích đúp để tham gia
                Meeting selectedMeeting = meetingListView.getSelectionModel().getSelectedItem();
                if (selectedMeeting != null) {
                    openMeetingRoom(selectedMeeting);
                }
            }
        });
        // ===========================================

        meetingListView.setItems(meetings);
    }

    @FXML
    private void handleCreateMeeting(ActionEvent event) {
        Dialog<Meeting> dialog = new Dialog<>();
        dialog.setTitle("Tạo phòng họp mới");
        dialog.setHeaderText("Nhập thông tin phòng họp");

        ButtonType createButtonType = new ButtonType("Tạo", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField();
        nameField.setPromptText("Tên phòng họp");
        TextArea descArea = new TextArea();
        descArea.setPromptText("Mô tả (tùy chọn)");
        descArea.setPrefRowCount(3);
        Spinner<Integer> maxParticipants = new Spinner<>(10, 500, 100, 10);

        VBox content = new VBox(10);
        content.getChildren().addAll(
                new Label("Tên phòng họp:"), nameField,
                new Label("Mô tả:"), descArea,
                new Label("Số người tối đa:"), maxParticipants
        );

        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {
                try {
                    String name = nameField.getText().trim();
                    if (name.isEmpty()) {
                        AlertUtil.showError("Vui lòng nhập tên phòng họp!");
                        return null;
                    }

                    Meeting meeting = meetingService.createMeeting(
                            name,
                            authService.getCurrentUser().getUserId(),
                            descArea.getText().trim(),
                            LocalDateTime.now(),
                            maxParticipants.getValue()
                    );

                    return meeting;
                } catch (SQLException e) {
                    AlertUtil.showError("Lỗi tạo phòng họp: " + e.getMessage());
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(meeting -> {
            if (meeting != null) {
                AlertUtil.showSuccess("Tạo phòng họp thành công!\nMã phòng: " + meeting.getMeetingCode());
                loadMyMeetings();
            }
        });
    }

    // === SỬA LỖI (Đây là lỗi chính) ===
    @FXML
    private void handleJoinMeeting(ActionEvent event) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Tham gia phòng họp");
        dialog.setHeaderText("Nhập mã phòng họp");
        dialog.setContentText("Mã phòng:");

        dialog.showAndWait().ifPresent(code -> {
            if (!code.trim().isEmpty()) {
                try {
                    Meeting meeting = meetingService.joinMeeting(code.trim().toUpperCase());
                    if (meeting != null) {
                        AlertUtil.showSuccess("Đang tham gia phòng họp: " + meeting.getMeetingName());

                        // LỖI CŨ:
                        // SceneManager.getInstance().switchScene("meeting-room.fxml", meeting.getMeetingName());

                        // CÁCH SỬA:
                        // Gọi hàm openMeetingRoom để đảm bảo meetingId được truyền đi
                        openMeetingRoom(meeting);

                    } else {
                        AlertUtil.showError("Không tìm thấy phòng họp với mã: " + code);
                    }
                } catch (SQLException e) {
                    AlertUtil.showError("Không tìm thấy phòng họp hoặc có lỗi: " + e.getMessage());
                }
            }
        });
    }
    // ===================================

    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            authService.logout();
            AlertUtil.showInfo("Đã đăng xuất thành công!");
            SceneManager.getInstance().switchScene("login.fxml", "Đăng nhập");
        } catch (SQLException e) {
            AlertUtil.showError("Lỗi đăng xuất: " + e.getMessage());
        }
    }

    private void loadMyMeetings() {
        try {
            meetings.clear();
            meetings.addAll(meetingService.getMyMeetings(
                    authService.getCurrentUser().getUserId()
            ));
        } catch (SQLException e) {
            AlertUtil.showError("Lỗi tải danh sách phòng họp: " + e.getMessage());
        }
    }
}