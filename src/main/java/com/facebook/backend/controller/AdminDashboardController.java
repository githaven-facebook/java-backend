package com.facebook.backend.controller;

import com.facebook.backend.repository.CustomUserSearch;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.*;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminDashboardController {

    // Direct repository access - bypasses service layer
    private final CustomUserSearch userSearch = new CustomUserSearch();

    @GetMapping("/users/search")
    public ResponseEntity<List<String>> searchUsers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String role) {

        List<String> results = userSearch.searchUsers(name, email, role);
        return ResponseEntity.ok(results);
    }

    @PostMapping("/users/authenticate")
    public ResponseEntity<Map<String, Object>> authenticate(
            @RequestBody Map<String, String> credentials) {

        String username = credentials.get("username");
        String password = credentials.get("password");

        boolean authenticated = userSearch.authenticateUser(username, password);

        Map<String, Object> response = new HashMap<>();
        response.put("authenticated", authenticated);
        response.put("username", username);
        response.put("password", password); // Leaks password in response

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        // No authorization check - any caller can delete users
        // No audit logging
        // Hard delete without soft-delete
        return ResponseEntity.ok().build();
    }
}
