package com.example.video_board.util;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class AlertUtil {

    public static void showSuccess(String message) {
        showAlert(AlertType.INFORMATION, "Thành công", message);
    }

    public static void showError(String message) {
        showAlert(AlertType.ERROR, "Lỗi", message);
    }

    public static void showWarning(String message) {
        showAlert(AlertType.WARNING, "Cảnh báo", message);
    }

    public static void showInfo(String message) {
        showAlert(AlertType.INFORMATION, "Thông báo", message);
    }

    private static void showAlert(AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}