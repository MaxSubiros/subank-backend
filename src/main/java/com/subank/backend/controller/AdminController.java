package com.subank.backend.controller;

import com.subank.backend.model.User;
import com.subank.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;

    // Llistar tots els usuaris — només ADMIN
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getAllUsers() {
        List<Map<String, Object>> users = userRepository.findAll()
                .stream()
                .map(u -> {
                    Map<String, Object> userMap = new java.util.HashMap<>();
                    userMap.put("id", u.getId());
                    userMap.put("email", u.getEmail());
                    userMap.put("fullName", u.getFullName());
                    userMap.put("role", u.getRole().name());
                    userMap.put("enabled", u.isEnabled());
                    return userMap;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    // Canviar l'estat d'un usuari — només ADMIN
    @PatchMapping("/users/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> toggleUser(@PathVariable String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuari no trobat"));
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);

        Map<String, Object> response = new java.util.HashMap<>();
        response.put("id", user.getId());
        response.put("enabled", user.isEnabled());
        response.put("message", "Estat actualitzat correctament");
        return ResponseEntity.ok(response);
    }
}