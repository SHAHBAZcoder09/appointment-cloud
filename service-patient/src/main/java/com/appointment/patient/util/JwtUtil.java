package com.appointment.patient.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class JwtUtil {
    private final String secret;

    public JwtUtil(@Value("${JWT_SECRET:appointment-cloud-secret-key-2026}") String secret) {
        this.secret = secret;
    }

    public String createToken(Integer userId, String username, String role, String displayName) {
        long exp = System.currentTimeMillis() + 86400_000L;
        String header = b64("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        String safeRole = role == null || role.isBlank() ? "PATIENT" : role;
        String safeName = displayName == null ? username : displayName;
        String payload = b64("{\"userId\":" + userId + ",\"username\":\"" + username + "\",\"role\":\"" + safeRole + "\",\"displayName\":\"" + safeName + "\",\"exp\":" + exp + "}");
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
