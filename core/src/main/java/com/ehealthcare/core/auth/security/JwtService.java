package com.ehealthcare.core.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey secretKey;
    private final long expirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") long expirationMs
    ) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public String generateToken(CurrentUser user) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(user.tenDangNhap())
                .claim("maTaiKhoan", user.maTaiKhoan())
                .claim("maNv", user.maNv())
                .claim("role", user.maVaiTro())
                .issuedAt(new Date(now))
                .expiration(new Date(now + expirationMs))
                .signWith(secretKey)
                .compact();
    }

    public CurrentUser parseToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return new CurrentUser(
                claims.get("maTaiKhoan", String.class),
                claims.getSubject(),
                claims.get("maNv", String.class),
                claims.get("role", String.class)
        );
    }

    public long getExpirationMs() {
        return expirationMs;
    }
}