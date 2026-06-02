package com.subank.backend.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    // Mapa IP → bucket de peticions
    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    // Mapa IP → timestamp de bloqueig
    private final ConcurrentHashMap<String, LocalDateTime> blockedIps =
            new ConcurrentHashMap<>();

    // Configuració
    private static final int MAX_REQUESTS = 5;           // intents màxims
    private static final Duration WINDOW = Duration.ofMinutes(1); // finestra
    private static final Duration BLOCK_DURATION = Duration.ofMinutes(1); // bloqueig

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // Només aplicar rate limiting als endpoints d'autenticació
        if (!request.getRequestURI().startsWith("/api/auth/")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String ip = getClientIp(request);

        // Comprovar si la IP està bloquejada
        if (isBlocked(ip)) {
            sendTooManyRequestsResponse(response, ip);
            return;
        }

        // Obtenir o crear bucket per aquesta IP
        Bucket bucket = buckets.computeIfAbsent(ip, this::createBucket);

        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
        } else {
            // Ha superat el límit — bloquejar la IP
            blockedIps.put(ip, LocalDateTime.now());
            sendTooManyRequestsResponse(response, ip);
        }
    }

    private boolean isBlocked(String ip) {
        LocalDateTime blockedAt = blockedIps.get(ip);
        if (blockedAt == null) return false;

        if (LocalDateTime.now().isAfter(blockedAt.plus(BLOCK_DURATION))) {
            // El bloqueig ha expirat — alliberar
            blockedIps.remove(ip);
            buckets.remove(ip);
            return false;
        }
        return true;
    }

    private Bucket createBucket(String ip) {
        Bandwidth limit = Bandwidth.classic(
                MAX_REQUESTS,
                Refill.intervally(MAX_REQUESTS, WINDOW)
        );
        return Bucket.builder().addLimit(limit).build();
    }

    private String getClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isEmpty()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private void sendTooManyRequestsResponse(
            HttpServletResponse response, String ip) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("""
                {
                  "status": 429,
                  "error": "Too Many Requests",
                  "message": "Massa intents fallits. Torna-ho a intentar en 5 minuts."
                }
                """);
    }

    // Mètode per desbloquejar una IP manualment (per a les proves)
    public void unblockIp(String ip) {
        blockedIps.remove(ip);
        buckets.remove(ip);
    }

    // Mètode per consultar l'estat (per a les proves)
    public boolean isIpBlocked(String ip) {
        return isBlocked(ip);
    }

    public java.util.Set<String> getBlockedIps() {
        return blockedIps.keySet();
    }

    public java.util.Set<String> getAllBucketIps() {
        return buckets.keySet();
    }
}