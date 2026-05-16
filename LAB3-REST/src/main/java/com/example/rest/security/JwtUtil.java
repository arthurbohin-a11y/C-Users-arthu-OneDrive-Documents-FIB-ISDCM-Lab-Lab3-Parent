package com.example.rest.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;

public class JwtUtil {
    // secret key generated for HS512
    private static final String SECRET = "my_secret_key_ultra_confidential_for_the_project_isdcm_2026_upc_barcelona";
    private static final Key KEY = Keys.hmacShaKeyFor(SECRET.getBytes());

    public static String generateToken(String username) {
        long nowMillis = System.currentTimeMillis();
        Date now = new Date(nowMillis);

        // 1 hour expiration
        Date exp = new Date(nowMillis + 3600000);

        return Jwts.builder()
                .setSubject(username)        // "sub"
                .setIssuedAt(now)            // "iat"
                .setExpiration(exp)          // "exp"
                .signWith(KEY, SignatureAlgorithm.HS512)
                .compact();
    }
}