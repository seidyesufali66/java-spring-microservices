package com.example.jwt_authentication.service;

import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import io.jsonwebtoken.Jwts;
import java.util.Date;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.security.core.userdetails.UserDetails;

@Service
public class JwtService {
    private final String secretKey;
    private final long expirationMs;
    public JwtService(
            @Value("${jwt.secret}") String secretKey,
            @Value("${jwt.expiration-ms}") long expirationMs) {

        this.secretKey = secretKey;
        this.expirationMs = expirationMs;
    }
    private SecretKey getSecretKey() {
        byte[]keyBytes= Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
}
public String generateToken(String username) {
        Date now = new Date();
        return  Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + expirationMs))
                .signWith(getSecretKey())
                .compact();
}
    private Claims extractAllClaims(String token) {

        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .sig().clear().add(Jwts.SIG.HS256).and()
                .build()
                .parseSignedClaims(token)
                .getPayload();

        if (claims.getSubject() == null ||
                claims.getSubject().isBlank() ||
                claims.getExpiration() == null) {

            throw new JwtException("Missing required claims");
        }

        return claims;
    }
    private SecretKey getSigningKey() {

        byte[] keyBytes = Decoders.BASE64.decode(secretKey);

        return Keys.hmacShaKeyFor(keyBytes);
    }
    public String extractUsername(String token) {

        return extractAllClaims(token).getSubject();
    }
    public Date extractExpiration(String token) {

        return extractAllClaims(token).getExpiration();
    }
    public boolean isTokenValid(
            String token,
            UserDetails userDetails) {

        try {

            Claims claims = extractAllClaims(token);

            return claims.getSubject()
                    .equals(userDetails.getUsername())
                    && claims.getExpiration().after(new Date());

        } catch (JwtException | IllegalArgumentException ex) {

            return false;
        }
    }
}
