package com.example.rest.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.util.Date;

public class JwtUtil {
    // secret key for HS512 (must be at least 64 bytes/512 bits for HS512)
    private static final String SECRET = "my_secret_key_ultra_confidential_for_the_project_isdcm_2026_upc_barcelona";

    public static String generateToken(String username) {
        long nowMillis = System.currentTimeMillis();
        Date now = new Date(nowMillis);

        // 1 hour expiration
        Date exp = new Date(nowMillis + 3600000);

        return Jwts.builder()
                .setSubject(username)        // "sub"
                .setIssuedAt(now)            // "iat"
                .setExpiration(exp)          // "exp"
                .signWith(SignatureAlgorithm.HS512, SECRET.getBytes())
                .compact();
    }
}