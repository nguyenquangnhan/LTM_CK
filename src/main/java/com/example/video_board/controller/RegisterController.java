package com.example.video_board.controller;

import com.example.video_board.service.AuthService;
import com.example.video_board.model.User;
import com.example.video_board.util.AlertUtil;
import com.example.video_board.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import java.sql.SQLException;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private TextField fullNameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Button registerButton;
    @FXML private Hyperlink loginLink;
    @FXML private Label errorLabel;

    private AuthService authService = AuthService.getInstance();


    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
    }

    @FXML
    private void handleRegister(ActionEvent event) {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // Validation
        if (username.isEmpty() || email.isEmpty() || fullName.isEmpty() ||
                password.isEmpty() || confirmPassword.isEmpty()) {
            showError("Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showError("Mật khẩu xác nhận không khớp!");
            return;
        }

        if (password.length() < 6) {
            showError("Mật khẩu phải có ít nhất 6 ký tự!");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showError("Email không hợp lệ!");
            return;
        }

        registerButton.setDisable(true);

        new Thread(() -> {
            try {
                User user = authService.register(username, email, fullName, password);

                javafx.application.Platform.runLater(() -> {
                    if (user != null) {
                        AlertUtil.showSuccess("Đăng ký thành công! Vui lòng đăng nhập.");
                        SceneManager.getInstance().switchScene("login.fxml", "Đăng nhập");
                    } else {
                        showError("Đăng ký thất bại. Vui lòng thử lại!");
                    }
                    registerButton.setDisable(false);
                });
            } catch (SQLException e) {
                javafx.application.Platform.runLater(() -> {
                    if (e.getMessage().contains("Duplicate entry")) {
                        showError("Tên đăng nhập hoặc email đã tồn tại!");
                    } else {
                        showError("Lỗi: " + e.getMessage());
                    }
                    registerButton.setDisable(false);
                });
            }
        }).start();
    }

    @FXML
    private void handleLoginLink(ActionEvent event) {
        SceneManager.getInstance().switchScene("login.fxml", "Đăng nhập");
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}
