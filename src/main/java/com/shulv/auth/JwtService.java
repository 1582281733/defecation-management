package com.shulv.auth;

import com.shulv.common.AuthUser;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;

public class JwtService {

    private static final String HEADER = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9";

    private final byte[] secret;
    private final long expireSeconds;

    public JwtService(String secret, long expireHours) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.expireSeconds = expireHours * 3600L;
    }

    public String create(long userId, String username) {
        long exp = Instant.now().getEpochSecond() + expireSeconds;
        String payload = userId + "\n" + username + "\n" + exp;
        String data = HEADER + "." + encode(payload.getBytes(StandardCharsets.UTF_8));
        return data + "." + encode(sign(data));
    }

    public AuthUser readUser(String header) {
        if (header == null || !header.startsWith("Bearer ")) {
            return null;
        }
        try {
            return parse(header.substring(7).trim());
        } catch (RuntimeException ex) {
            return null;
        }
    }

    private AuthUser parse(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return null;
        }
        String data = parts[0] + "." + parts[1];
        byte[] actual = decode(parts[2]);
        if (actual == null || !MessageDigest.isEqual(sign(data), actual)) {
            return null;
        }
        byte[] payloadBytes = decode(parts[1]);
        if (payloadBytes == null) {
            return null;
        }
        String[] fields = new String(payloadBytes, StandardCharsets.UTF_8).split("\n");
        if (fields.length != 3) {
            return null;
        }
        long exp = Long.parseLong(fields[2]);
        if (exp < Instant.now().getEpochSecond()) {
            return null;
        }
        return new AuthUser(Long.parseLong(fields[0]), fields[1]);
    }

    private byte[] sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            throw new IllegalStateException("无法签发登录凭证", ex);
        }
    }

    private String encode(byte[] raw) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
    }

    private byte[] decode(String raw) {
        try {
            return Base64.getUrlDecoder().decode(raw);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
