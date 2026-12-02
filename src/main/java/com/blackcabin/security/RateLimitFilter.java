package com.blackcabin.security;

import com.blackcabin.config.AppProperties;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Per-IP rate limiting for public write endpoints (booking, checkout, login) to blunt spam
 * reservations and brute-force attempts.
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final AppProperties.RateLimit config;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public RateLimitFilter(AppProperties properties) {
        this.config = properties.rateLimit();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (config == null || !config.enabled() || !isLimited(request)) {
            filterChain.doFilter(request, response);
            return;
        }
        String key = clientIp(request) + ":" + request.getRequestURI();
        Bucket bucket = buckets.computeIfAbsent(key, ignored -> newBucket());
        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
            return;
        }
        response.setStatus(429);
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().write("Too many requests. Please wait a moment and try again.");
    }

    private boolean isLimited(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path.startsWith("/api/webhooks/")) {
            return false;
        }
        if ("POST".equalsIgnoreCase(request.getMethod())) {
            return path.equals("/book") || path.equals("/login") || path.startsWith("/checkout/");
        }
        return false;
    }

    private Bucket newBucket() {
        int capacity = Math.max(1, config.capacity());
        int minutes = Math.max(1, config.refillMinutes());
        Bandwidth limit = Bandwidth.classic(capacity, Refill.greedy(capacity, Duration.ofMinutes(minutes)));
        return Bucket.builder().addLimit(limit).build();
    }

    private static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
