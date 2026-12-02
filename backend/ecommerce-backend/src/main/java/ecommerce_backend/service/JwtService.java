package ecommerce_backend.service;


import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ecommerce_backend.entity.User;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration}")
    private long expiration;

    private SecretKey getSigningKey() {

        byte[] keyBytes = Decoders.BASE64.decode(secret);

        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(User user) {

        List<String> roles = user.getAuthorities()
            .stream()
            .map(authority -> authority.getAuthority())
            .toList();

        Date now = new Date();

        return Jwts.builder()
            .subject(user.getEmail())
            .claim("roles", roles)
            .issuedAt(now)
            .expiration(new Date(now.getTime() + expiration))
            .signWith(getSigningKey())
            .compact();
    }

    public String extractUsername(String token) {

        return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .getSubject();
    }

    public boolean isTokenValid(String token) {

        try {
            Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token);

            return true;

        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    public long getExpiration() {
        return expiration;
    }
}
