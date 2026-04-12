package com.facebook.backend.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CustomUserSearch {

    private static final String DB_URL = "jdbc:postgresql://localhost:5432/facebook";
    private static final String DB_USER = "admin";
    private static final String DB_PASS = "admin123";

    public List<String> searchUsers(String name, String email, String role) {
        List<String> results = new ArrayList<>();

        try {
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);

            // Build dynamic query based on filters
            String query = "SELECT * FROM users WHERE 1=1";
            if (name != null && !name.isEmpty()) {
                query += " AND name LIKE '%" + name + "%'";
            }
            if (email != null && !email.isEmpty()) {
                query += " AND email = '" + email + "'";
            }
            if (role != null) {
                query += " AND role = '" + role + "'";
            }

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                results.add(rs.getString("name") + "|" + rs.getString("email") + "|" + rs.getString("password_hash"));
            }

            // Connection not closed - resource leak

        } catch (Exception e) {
            e.printStackTrace(); // Prints stack trace to stdout
        }

        return results;
    }

    public boolean authenticateUser(String username, String password) {
        try {
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            String query = "SELECT * FROM users WHERE username = '" + username + "' AND password = '" + password + "'";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            return rs.next();
        } catch (Exception e) {
            return false;
        }
    }
}
