package com.example.SecondStore.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class TokenUtil {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String TOKEN_SEPARATOR = ".";

    @Value("${app.auth.secret:wuzhiyin-demo-secret}")
    private String secret;

    @Value("${app.auth.expire-hours:24}")
    private long expireHours;

    public String createToken(String role, Integer userId) {
        long expireAt = System.currentTimeMillis() + expireHours * 60L * 60L * 1000L;
        String payload = role + ":" + userId + ":" + expireAt;
        String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        return encodedPayload + TOKEN_SEPARATOR + sign(encodedPayload);
    }

    public TokenPayload verify(String token) {
        if (token == null || !token.contains(TOKEN_SEPARATOR)) {
            return null;
        }
        String[] parts = token.split("\\.");
        if (parts.length != 2) {
            return null;
        }
        String payloadPart = parts[0];
        String signature = parts[1];
        if (!sign(payloadPart).equals(signature)) {
            return null;
        }
        try {
            String payload = new String(Base64.getUrlDecoder().decode(payloadPart), StandardCharsets.UTF_8);
            String[] values = payload.split(":");
            if (values.length != 3) {
                return null;
            }
            long expireAt = Long.parseLong(values[2]);
            if (expireAt < System.currentTimeMillis()) {
                return null;
            }
            return new TokenPayload(values[0], Integer.parseInt(values[1]), expireAt);
        } catch (Exception e) {
            return null;
        }
    }

    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            byte[] signature = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signature);
        } catch (Exception e) {
            throw new IllegalStateException("Token 签名失败", e);
        }
    }

    public static class TokenPayload {
        private final String role;
        private final Integer userId;
        private final long expireAt;

        public TokenPayload(String role, Integer userId, long expireAt) {
            this.role = role;
            this.userId = userId;
            this.expireAt = expireAt;
        }

        public String getRole() {
            return role;
        }

        public Integer getUserId() {
            return userId;
        }

        public long getExpireAt() {
            return expireAt;
        }
    }
}
