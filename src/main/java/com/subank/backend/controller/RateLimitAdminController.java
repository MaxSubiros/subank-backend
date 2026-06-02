package com.subank.backend.controller;

import com.subank.backend.config.RateLimitingFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/rate-limit")
@RequiredArgsConstructor
public class RateLimitAdminController {

    private final RateLimitingFilter rateLimitingFilter;

    // Desbloquejar una IP — útil durant les proves
    @DeleteMapping("/block/{ip}")
    public ResponseEntity<Map<String, String>> unblock(@PathVariable String ip) {
        rateLimitingFilter.unblockIp(ip);
        return ResponseEntity.ok(Map.of(
                "message", "IP desbloquejada: " + ip,
                "ip", ip
        ));
    }

    // Consultar si una IP està bloquejada
    @GetMapping("/block/{ip}")
    public ResponseEntity<Map<String, Object>> status(@PathVariable String ip) {
        boolean blocked = rateLimitingFilter.isIpBlocked(ip);
        return ResponseEntity.ok(Map.of(
                "ip", ip,
                "blocked", blocked
        ));
    }

    @GetMapping("/blocks")
    public ResponseEntity<Map<String, Object>> listBlocked() {
        return ResponseEntity.ok(Map.of(
                "blockedIps", rateLimitingFilter.getBlockedIps(),
                "allBuckets", rateLimitingFilter.getAllBucketIps()
        ));
    }
}