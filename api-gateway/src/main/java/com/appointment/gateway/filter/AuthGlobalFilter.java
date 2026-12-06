package com.appointment.gateway.filter;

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
import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    @Value("${JWT_SECRET:appointment-cloud-secret-key-2026}")
    private String secret;

    private static final List<String> WHITE_LIST = List.of(
            "/patient/login",
            "/patient/register",
            "/schedule/config",
            "/schedule/findAll",
            "/schedule/find/",
            "/appointment/lb/port",
            "/appointment/degrade/"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        if (request.getMethod() == HttpMethod.OPTIONS) {
            return chain.filter(exchange);
        }

        String path = request.getURI().getPath();
        for (String prefix : WHITE_LIST) {
            if (path.startsWith(prefix)) {
                return chain.filter(exchange);
            }
        }

        String auth = request.getHeaders().getFirst("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            return unauthorized(exchange);
        }
        String token = auth.substring(7);
        if (!verifyToken(token)) {
            return unauthorized(exchange);
        }

        String payload = payload(token);
        String role = claimText(payload, "role");
        String username = claimText(payload, "username");
        String displayName = claimText(payload, "displayName");
        String userId = claimNumber(payload, "userId");
        ServerHttpRequest mutated = request.mutate()
                .headers(headers -> {
                    headers.set("X-User-Id", userId == null ? "0" : userId);
                    headers.set("X-Username", username == null ? "" : username);
                    headers.set("X-Display-Name", displayName == null ? "" : displayName);
                    headers.set("X-User-Role", role == null ? "PATIENT" : role);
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

    private String payload(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return "";
            return new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "";
        }
    }

    private String claimText(String payload, String name) {
        Matcher matcher = Pattern.compile("\"" + name + "\"\\s*:\\s*\"([^\"]*)\"").matcher(payload);
        return matcher.find() ? matcher.group(1) : null;
    }

    private String claimNumber(String payload, String name) {
        Matcher matcher = Pattern.compile("\"" + name + "\"\\s*:\\s*(\\d+)").matcher(payload);
        return matcher.find() ? matcher.group(1) : null;
    }

    private boolean verifyToken(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) return false;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String expectedSig = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal((parts[0] + "." + parts[1]).getBytes(StandardCharsets.UTF_8)));
            if (!expectedSig.equals(parts[2])) return false;

            Matcher exp = Pattern.compile("\"exp\"\\s*:\\s*(\\d+)").matcher(payload(token));
            return exp.find() && Long.parseLong(exp.group(1)) > System.currentTimeMillis();
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
