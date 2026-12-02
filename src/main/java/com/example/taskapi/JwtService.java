package com.example.taskapi;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    // 學習用密鑰（至少 32 字元）。正式環境要改用環境變數，不能寫死在程式裡
    private static final String SECRET = "change-this-to-a-long-random-secret-key-123456";
    private static final long EXPIRATION_MS = 2 * 60 * 60 * 1000; // 2 小時

    private final SecretKey key = Keys.hmacShaKeyFor(
            System.getenv().getOrDefault("JWT_SECRET",
                    "change-this-to-a-long-random-secret-key-123456").getBytes(StandardCharsets.UTF_8));
    
    public String generateToken(Long userId, String username) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + EXPIRATION_MS))
                .signWith(key)
                .compact();
    }

    // 驗證失敗（過期、被竄改）會丟出例外
    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}