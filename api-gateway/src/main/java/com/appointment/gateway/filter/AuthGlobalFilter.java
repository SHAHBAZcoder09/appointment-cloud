package com.appointment.gateway.filter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${JWT_SECRET}")
    private String secret;

    @Value("${JWT_ISSUER:appointment-cloud}")
    private String issuer;

    @Value("${JWT_AUDIENCE:appointment-portals}")
    private String audience;

    private static final List<String> WHITE_LIST = List.of(
            "/patient/login",
            "/patient/register",
            "/schedule/config",
            "/schedule/findAll",
            "/schedule/find/",
            "/limited/",
            "/age/",
            "/appointment/lb/port",
            "/appointment/degrade/"
    );

    private static final int LOGIN_LIMIT = 10;
    private static final long LOGIN_WINDOW_MS = 60_000;
    private final Map<String, LoginWindow> loginWindows = new ConcurrentHashMap<>();

    private static final class LoginWindow {
        private final long start;
        private final AtomicInteger count = new AtomicInteger(0);

        private LoginWindow(long start) {
            this.start = start;
        }
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        if (request.getMethod() == HttpMethod.OPTIONS) {
            return chain.filter(exchange);
        }

        String path = request.getURI().getPath();
        if ("/patient/login".equals(path) && request.getMethod() == HttpMethod.POST) {
            String ip = request.getRemoteAddress() == null
                    ? "unknown"
                    : request.getRemoteAddress().getAddress().getHostAddress();
            LoginWindow window = loginWindows.compute(ip, (key, existing) -> {
                long now = System.currentTimeMillis();
                if (existing == null || now - existing.start >= LOGIN_WINDOW_MS) {
                    return new LoginWindow(now);
                }
                return existing;
            });
            if (window.count.incrementAndGet() > LOGIN_LIMIT) {
                return tooManyRequests(exchange);
            }
        }

        for (String prefix : WHITE_LIST) {
            if (path.startsWith(prefix)) {
                return chain.filter(exchange);
            }
        }

        String auth = request.getHeaders().getFirst("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            return unauthorized(exchange);
        }

        JsonNode claims = verifiedClaims(auth.substring(7));
        if (claims == null) {
            return unauthorized(exchange);
        }

        String role = claims.path("role").asText("PATIENT");
        String username = claims.path("username").asText("");
        String displayName = claims.path("displayName").asText("");
        String userId = claims.path("userId").asText("0");
        exchange.getAttributes().put("AUDIT_USER_ID", userId);
        exchange.getAttributes().put("AUDIT_ROLE", role);
        ServerHttpRequest mutated = request.mutate()
                .headers(headers -> {
                    headers.set("X-User-Id", userId);
                    headers.set("X-Username", username);
                    headers.set("X-Display-Name", displayName);
                    headers.set("X-User-Role", role);
                })
                .build();
        return chain.filter(exchange.mutate().request(mutated).build());
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] bytes = "{\"code\":401,\"message\":\"Unauthorized: please log in first\"}".getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    private Mono<Void> tooManyRequests(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] bytes = "{\"code\":429,\"message\":\"Too many login attempts. Try again in a minute.\"}"
                .getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    private JsonNode verifiedClaims(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return null;

            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String expectedSig = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal((parts[0] + "." + parts[1]).getBytes(StandardCharsets.UTF_8)));
            if (!MessageDigest.isEqual(expectedSig.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) {
                return null;
            }

            JsonNode claims = mapper.readTree(Base64.getUrlDecoder().decode(parts[1]));
            long now = System.currentTimeMillis();
            if (!issuer.equals(claims.path("iss").asText())) {
                return null;
            }
            if (!audience.equals(claims.path("aud").asText())) {
                return null;
            }
            long nbf = claims.path("nbf").asLong(0);
            if (nbf > now + 30_000L) {
                return null;
            }
            long exp = claims.path("exp").asLong(0);
            return exp > now ? claims : null;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
