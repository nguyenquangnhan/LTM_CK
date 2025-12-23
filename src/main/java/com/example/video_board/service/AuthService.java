package com.example.video_board.service;

import com.example.video_board.dao.UserDAO;
import com.example.video_board.model.User;

import java.sql.SQLException;

public class AuthService {

    private static final AuthService instance = new AuthService();

    private UserDAO userDAO = new UserDAO();
    private User currentUser;
    private AuthService() {
        // Có thể để trống
    }
    public static AuthService getInstance() {
        return instance;
    }

    public User login(String username, String password) throws SQLException {
        currentUser = userDAO.login(username, password);
        return currentUser;
    }

    public User register(String username, String email, String fullName, String password) throws SQLException {
        User user = new User(username, email, fullName);
        return userDAO.register(user, password);
    }

    public void logout() throws SQLException {
        if (currentUser != null) {
            userDAO.logout(currentUser.getUserId());
            currentUser = null;
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}