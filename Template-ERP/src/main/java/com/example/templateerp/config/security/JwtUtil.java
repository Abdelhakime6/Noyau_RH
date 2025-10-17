//package com.example.templateerp.config.security;
//
//import io.jsonwebtoken.*;
//import io.jsonwebtoken.security.Keys;
//import jakarta.annotation.PostConstruct;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.stereotype.Component;
//
//import java.security.Key;
//import java.util.Collection;
//import java.util.*;
//import java.util.List;
//import java.util.stream.Collectors;
//@Component
//public class JwtUtil {
//    private Key secretKey;
//    private static final long EXPIRATION_MS = 3600000;
//
//    @PostConstruct
//    public void init() {
//        this.secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
//    }
//
//    public String generateToken(String email, Collection<? extends GrantedAuthority> authorities) {
//        List<String> authList = authorities.stream()
//                .map(GrantedAuthority::getAuthority)
//                .collect(Collectors.toList());
//
//        return Jwts.builder()
//                .setSubject(email)
//                .claim("authorities", authList)
//                .setIssuedAt(new Date())
//                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
//                .signWith(secretKey, SignatureAlgorithm.HS256)
//                .compact();
//    }
//
//    public List<String> extractAuthorities(String token) {
//        return Jwts.parserBuilder()
//                .setSigningKey(secretKey)
//                .build()
//                .parseClaimsJws(token)
//                .getBody()
//                .get("authorities", List.class);
//    }
//
//    public String extractEmail(String token) {
//        return Jwts.parserBuilder()
//                .setSigningKey(secretKey)
//                .build()
//                .parseClaimsJws(token)
//                .getBody()
//                .getSubject();
//    }
//
//    public boolean validateToken(String token) {
//        try {
//            Jwts.parserBuilder()
//                    .setSigningKey(secretKey)
//                    .build()
//                    .parseClaimsJws(token);
//            return true;
//        } catch (JwtException | IllegalArgumentException e) {
//            return false;
//        }
//    }
//}

package com.example.templateerp.config.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.Key;
import java.util.Collection;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtUtil {
    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);
    private Key secretKey;
    private static final long EXPIRATION_MS = 3600000;

    @PostConstruct
    public void init() {
        this.secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        logger.info("JwtUtil initialized with new secret key");
    }

    public String generateToken(String email, Collection<? extends GrantedAuthority> authorities) {
        logger.info("=== JWT TOKEN GENERATION ===");
        logger.info("Email: {}", email);
        logger.info("Raw authorities from Spring Security: {}",
                authorities.stream().map(GrantedAuthority::getAuthority).collect(Collectors.toList()));

        List<String> authList = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        logger.info("Final authorities in token: {}", authList);

        String token = Jwts.builder()
                .setSubject(email)
                .claim("authorities", authList)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();

        logger.info("Generated token (first 50 chars): {}", token.substring(0, Math.min(50, token.length())));
        return token;
    }

    public List<String> extractAuthorities(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            List<String> authorities = (List<String>) claims.get("authorities");

            logger.info("=== JWT TOKEN EXTRACTION ===");
            logger.info("Token subject: {}", claims.getSubject());
            logger.info("Extracted authorities: {}", authorities);
            logger.info("Token expiration: {}", claims.getExpiration());
            logger.info("Current time: {}", new Date());

            return authorities != null ? authorities : Collections.emptyList();
        } catch (Exception e) {
            logger.error("Error extracting authorities from token: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    public String extractEmail(String token) {
        try {
            String email = Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();

            logger.info("Extracted email: {}", email);
            return email;
        } catch (Exception e) {
            logger.error("Error extracting email from token: {}", e.getMessage());
            return null;
        }
    }

    public boolean validateToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            boolean isValid = claims.getExpiration().after(new Date());
            logger.info("Token validation: {} (expires: {})", isValid ? "SUCCESS" : "EXPIRED", claims.getExpiration());
            return isValid;
        } catch (ExpiredJwtException e) {
            logger.error("Token expired: {}", e.getMessage());
            return false;
        } catch (JwtException | IllegalArgumentException e) {
            logger.error("Token validation FAILED: {}", e.getMessage());
            return false;
        }
    }
}