package com.example.video_board.controller;

import com.example.video_board.service.AuthService;
import com.example.video_board.model.User;
import com.example.video_board.util.AlertUtil;
import com.example.video_board.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import java.sql.SQLException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Hyperlink registerLink;
    @FXML private Label errorLabel;
    @FXML private ProgressIndicator loadingIndicator;

    private AuthService authService = AuthService.getInstance();

    @FXML
    public void initialize() {
        loadingIndicator.setVisible(false);
        errorLabel.setVisible(false);
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        loadingIndicator.setVisible(true);
        loginButton.setDisable(true);

        new Thread(() -> {
            try {
                User user = authService.login(username, password);

                javafx.application.Platform.runLater(() -> {
                    if (user != null) {
                        AlertUtil.showSuccess("Đăng nhập thành công!");
                        SceneManager.getInstance().switchScene("dashboard.fxml", "Dashboard");
                    } else {
                        showError("Tên đăng nhập hoặc mật khẩu không đúng!");
                    }
                    loadingIndicator.setVisible(false);
                    loginButton.setDisable(false);
                });
            } catch (SQLException e) {
                javafx.application.Platform.runLater(() -> {
                    showError("Lỗi kết nối: " + e.getMessage());
                    loadingIndicator.setVisible(false);
                    loginButton.setDisable(false);
                });
            }
        }).start();
    }

    @FXML
    private void handleRegisterLink(ActionEvent event) {
        SceneManager.getInstance().switchScene("register.fxml", "Đăng ký");
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}
