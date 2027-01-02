package com.elleined.socialmediaapi.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;

@Service
public class JWTService {
    private static final String BEARER_PREFIX = "Bearer ";

    private final SecretKey signingKey;
    private final long expiration;
    private final long refreshExpiration;

    public JWTService(
            @Value("${application.security.jwt.secret}") String key,
            @Value("${application.security.jwt.expiration}") long expiration,
            @Value("${application.security.jwt.refresh-token.expiration}") long refreshExpiration) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(key));
        this.expiration = expiration;
        this.refreshExpiration = refreshExpiration;
    }

    public String generateToken(String email) {
        return this.generateToken(email, expiration);
    }

    public String generateRefreshToken(String email) {
        return generateToken(email, refreshExpiration);
    }

    private String generateToken(String email, long expiration) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .claims(new HashMap<>())
                .subject(email)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expiration))
                .signWith(signingKey)
                .compact();
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(extractRawToken(token))
                .getPayload();
    }

    public boolean isClaimsValid(Claims claims, UserDetails userDetails) {
        String email = claims.getSubject();
        Date expirationDate = claims.getExpiration();
        return email != null
                && email.equals(userDetails.getUsername())
                && expirationDate != null
                && !expirationDate.before(new Date());
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        return isClaimsValid(extractAllClaims(token), userDetails);
    }

    private String extractRawToken(String token) {
        if (token != null && token.startsWith(BEARER_PREFIX)) {
            return token.substring(BEARER_PREFIX.length());
        }
        return token;
    }

    public String getEmail(String token) {
        return extractAllClaims(token).getSubject();
    }
}
