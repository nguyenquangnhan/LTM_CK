module com.example.video_board {
    // JavaFX modules
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires javafx.web;
    requires javafx.swing;        // ← THÊM DÒNG NÀY

    // Java modules
    requires java.sql;
    requires java.desktop;        // ← Đảm bảo có dòng này
    requires java.datatransfer;

    // External libraries
    requires com.zaxxer.hikari;
    requires org.java_websocket;
    requires com.google.gson;
    requires jbcrypt;
    requires webcam.capture;
    requires org.slf4j;

    // Open packages for JavaFX FXML
    opens com.example.video_board to javafx.fxml;
    opens com.example.video_board.controller to javafx.fxml;
    opens com.example.video_board.model to javafx.fxml;

    // Export packages
    exports com.example.video_board;
    exports com.example.video_board.controller;
    exports com.example.video_board.model;
    exports com.example.video_board.util;
    exports com.example.video_board.service;
    exports com.example.video_board.client;
}