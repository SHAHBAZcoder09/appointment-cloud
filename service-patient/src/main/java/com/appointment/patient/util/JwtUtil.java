package com.appointment.patient.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class JwtUtil {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private final String secret;
    private final String issuer;
    private final String audience;

    public JwtUtil(@Value("${JWT_SECRET}") String secret,
                   @Value("${JWT_ISSUER:appointment-cloud}") String issuer,
                   @Value("${JWT_AUDIENCE:appointment-portals}") String audience) {
        this.secret = secret;
        this.issuer = issuer;
        this.audience = audience;
    }

    public String createToken(Integer userId, String username, String role, String displayName) {
        long now = System.currentTimeMillis();
        long exp = now + 86400_000L;
        String header = b64("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        String safeRole = role == null || role.isBlank() ? "PATIENT" : role;
        String safeName = displayName == null ? username : displayName;
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("iss", issuer);
        claims.put("aud", audience);
        claims.put("iat", now);
        claims.put("nbf", now);
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("role", safeRole);
        claims.put("displayName", safeName);
        claims.put("exp", exp);
        String payload;
        try {
            payload = b64(MAPPER.writeValueAsString(claims));
        } catch (Exception e) {
            throw new IllegalStateException("Could not build token claims", e);
        }
        String sig = sign(header + "." + payload);
        return header + "." + payload + "." + sig;
    }

    private static String b64(String s) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
