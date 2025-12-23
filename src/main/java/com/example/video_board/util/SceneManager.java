package com.example.video_board.util;

import com.example.video_board.util.AlertUtil;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;

public class SceneManager {
    private static SceneManager instance;
    private Stage primaryStage;

    private SceneManager() {}

    public static SceneManager getInstance() {
        if (instance == null) {
            instance = new SceneManager();
        }
        return instance;
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    // === THÊM HÀM NÀY ===
    /**
     * Lấy Stage chính của ứng dụng
     */
    public Stage getPrimaryStage() {
        return this.primaryStage;
    }
    // ======================

    public void switchScene(String fxmlFile, String title) {
        try {
            // CÁCH 1: Load từ resources/fxml/
            URL fxmlUrl = getClass().getResource("/fxml/" + fxmlFile);

            // CÁCH 2: Nếu cách 1 không work, thử load trực tiếp
            if (fxmlUrl == null) {
                fxmlUrl = getClass().getResource("/" + fxmlFile);
            }

            // CÁCH 3: Nếu vẫn không work, thử từ package
            if (fxmlUrl == null) {
                fxmlUrl = getClass().getClassLoader().getResource("fxml/" + fxmlFile);
            }

            // Kiểm tra URL có null không
            if (fxmlUrl == null) {
                System.err.println("❌ KHÔNG TÌM THẤY FILE: " + fxmlFile);
                System.err.println("Đường dẫn đã thử:");
                System.err.println("  - /fxml/" + fxmlFile);
                System.err.println("  - /" + fxmlFile);
                System.err.println("  - fxml/" + fxmlFile);
                AlertUtil.showError("Không thể tải giao diện: " + fxmlFile + "\nVui lòng kiểm tra file FXML!");
                return;
            }

            System.out.println("✅ Tìm thấy file: " + fxmlUrl);

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            Scene scene = new Scene(root);

            primaryStage.setScene(scene);
            primaryStage.setTitle(title);
            primaryStage.show();

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("❌ LỖI KHI LOAD FXML: " + fxmlFile);
            AlertUtil.showError("Không thể tải giao diện: " + fxmlFile + "\n\nLỗi: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ LỖI KHÔNG XÁC ĐỊNH: " + e.getMessage());
            AlertUtil.showError("Lỗi hệ thống: " + e.getMessage());
        }
    }

    /**
     * Phương thức debug để kiểm tra các file resources
     */
    public void debugResources() {
        System.out.println("=== DEBUG RESOURCES ===");

        String[] files = {"login.fxml", "register.fxml", "dashboard.fxml", "meeting-room.fxml"};

        for (String file : files) {
            URL url1 = getClass().getResource("/fxml/" + file);
            URL url2 = getClass().getResource("/" + file);
            URL url3 = getClass().getClassLoader().getResource("fxml/" + file);

            System.out.println("\nFile: " + file);
            System.out.println("  /fxml/" + file + " → " + (url1 != null ? "✅ OK" : "❌ NOT FOUND"));

        }

        System.out.println("======================\n");
    }
}