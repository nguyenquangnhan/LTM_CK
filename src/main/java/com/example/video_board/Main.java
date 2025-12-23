package com.example.video_board;

import com.example.video_board.util.SceneManager;
import com.example.video_board.config.DatabaseConfig;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.setPrimaryStage(primaryStage);

        // DEBUG: Kiểm tra resources
        sceneManager.debugResources();

        primaryStage.setWidth(1200);
        primaryStage.setHeight(800);
        primaryStage.setResizable(true);

        // Load login screen
        sceneManager.switchScene("login.fxml", "Đăng nhập - Hệ thống Họp Online");
    }

    @Override
    public void stop() {
        // Cleanup
        DatabaseConfig.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}