package com.example.video_board.dao;

import com.example.video_board.config.DatabaseConfig;
import com.example.video_board.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class UserDAO {

    public User register(User user, String password) throws SQLException {
        String sql = "INSERT INTO users (user_id, username, email, password_hash, full_name, status) " +
                "VALUES (?, ?, ?, ?, ?, 'active')";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String userId = UUID.randomUUID().toString();
            String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());

            stmt.setString(1, userId);
            stmt.setString(2, user.getUsername());
            stmt.setString(3, user.getEmail());
            stmt.setString(4, passwordHash);
            stmt.setString(5, user.getFullName());

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                user.setUserId(userId);
                user.setPasswordHash(passwordHash);
                return user;
            }
            return null;
        }
    }

    public User login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND status = 'active'";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                if (BCrypt.checkpw(password, storedHash)) {
                    User user = mapResultSetToUser(rs);
                    updateLastLogin(user.getUserId());
                    setOnlineStatus(user.getUserId(), true);
                    return user;
                }
            }
            return null;
        }
    }

    public void logout(String userId) throws SQLException {
        setOnlineStatus(userId, false);
    }

    public User findById(String userId) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            return null;
        }
    }

    public List<User> findAll() throws SQLException {
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        List<User> users = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }
        return users;
    }

    public boolean updateProfile(User user) throws SQLException {
        String sql = "UPDATE users SET full_name = ?, email = ?, phone = ?, avatar_url = ? " +
                "WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPhone());
            stmt.setString(4, user.getAvatarUrl());
            stmt.setString(5, user.getUserId());

            return stmt.executeUpdate() > 0;
        }
    }

    private void setOnlineStatus(String userId, boolean isOnline) throws SQLException {
        String sql = "UPDATE users SET is_online = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, isOnline);
            stmt.setString(2, userId);
            stmt.executeUpdate();
        }
    }

    private void updateLastLogin(String userId) throws SQLException {
        String sql = "UPDATE users SET last_login = NOW() WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, userId);
            stmt.executeUpdate();
        }
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getString("user_id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setOnline(rs.getBoolean("is_online"));
        user.setAdmin(rs.getBoolean("is_admin"));
        user.setAdminLevel(rs.getInt("admin_level"));
        user.setAvatarUrl(rs.getString("avatar_url"));
        user.setPhone(rs.getString("phone"));
        user.setStatus(rs.getString("status"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) user.setCreatedAt(createdAt.toLocalDateTime());

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) user.setUpdatedAt(updatedAt.toLocalDateTime());

        Timestamp lastLogin = rs.getTimestamp("last_login");
        if (lastLogin != null) user.setLastLogin(lastLogin.toLocalDateTime());

        return user;
    }
}