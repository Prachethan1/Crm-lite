package com.crm_backend.crm.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class JwtService {
    private final Key key;
    private final long expMillis;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expirationSeconds}") long expSeconds) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.expMillis = expSeconds * 1000;
    }

    public String createToken(String userId, String email) {
//        long now = System.currentTimeMillis();
//        return Jwts.builder()
//                .setSubject(userId)
//                .addClaims(Map.of("email", email))
//                .setIssuedAt(new Date(now))
//                .setExpiration(new Date(now + expMillis))
//                .signWith(key, SignatureAlgorithm.HS256)
//                .compact();

        Map<String, Object> claims = new HashMap<>();
        claims.put("email", email);

        long nowMillis = System.currentTimeMillis();
        Date now = new Date(nowMillis);

        return Jwts.builder()
                .claims(claims)             // New style (instead of addClaims)
                .subject(userId)             // .subject() instead of setSubject
                .issuedAt(now)
                .expiration(new Date(nowMillis + expMillis))
                .signWith(key)               // key is a SecretKey from Keys.hmacShaKeyFor(...)
                .compact();
    }

    public Jws<Claims> parse(String token) {
//        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
        return Jwts.parser()                  // ✅ not parserBuilder() in latest API
                .verifyWith((SecretKey) key)               // key must be a SecretKey
                .build()
                .parseSignedClaims(token);
    }
}

