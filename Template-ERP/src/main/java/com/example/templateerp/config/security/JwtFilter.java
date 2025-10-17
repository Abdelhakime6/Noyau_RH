//package com.example.templateerp.config.security;
//
//import io.jsonwebtoken.ExpiredJwtException;
//import io.jsonwebtoken.JwtException;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Component;
//import org.springframework.web.filter.OncePerRequestFilter;
//
//import java.io.IOException;
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Component
//public class JwtFilter extends OncePerRequestFilter {
//
//    @Autowired
//    private JwtUtil jwtUtil;
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request,
//                                    HttpServletResponse response,
//                                    FilterChain chain)
//            throws ServletException, IOException {
//
//        try {
//            String token = extractToken(request);
//
//            if (token != null && jwtUtil.validateToken(token)) {
//                String username = jwtUtil.extractEmail(token);
//                List<String> authorities = jwtUtil.extractAuthorities(token);
//
//                if (username != null && authorities != null) {
//                    List<SimpleGrantedAuthority> grantedAuthorities = authorities.stream()
//                            .map(SimpleGrantedAuthority::new)
//                            .collect(Collectors.toList());
//
//                    var authentication = new UsernamePasswordAuthenticationToken(
//                            username,
//                            null,
//                            grantedAuthorities
//                    );
//                    SecurityContextHolder.getContext().setAuthentication(authentication);
//                }
//            }
//        } catch (ExpiredJwtException ex) {
//            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token expired");
//            return;
//        } catch (JwtException | IllegalArgumentException ex) {
//            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
//            return;
//        }
//
//        chain.doFilter(request, response);
//    }
//
//    private String extractToken(HttpServletRequest request) {
//        String header = request.getHeader("Authorization");
//        if (header != null && header.startsWith("Bearer ")) {
//            return header.substring(7);
//        }
//        return null;
//    }
//}

package com.example.templateerp.config.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtFilter.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        String requestURI = request.getRequestURI();
        String method = request.getMethod();

        // Only log for conges endpoints to avoid spam
        boolean isCongesEndpoint = requestURI.contains("/api/conges");

        if (isCongesEndpoint) {
            logger.info("=== JWT FILTER PROCESSING ===");
            logger.info("Request: {} {}", method, requestURI);
        }

        try {
            String token = extractToken(request);
            if (isCongesEndpoint) {
                logger.info("Token extracted: {}", token != null ? "YES (length: " + token.length() + ")" : "NO");
            }

            if (token != null && jwtUtil.validateToken(token)) {
                String username = jwtUtil.extractEmail(token);
                List<String> authorities = jwtUtil.extractAuthorities(token);

                if (isCongesEndpoint) {
                    logger.info("Token validation successful:");
                    logger.info("- Username: {}", username);
                    logger.info("- Authorities from token: {}", authorities);
                }

                if (username != null && authorities != null) {
                    List<SimpleGrantedAuthority> grantedAuthorities = authorities.stream()
                            .map(SimpleGrantedAuthority::new)
                            .collect(Collectors.toList());

                    if (isCongesEndpoint) {
                        logger.info("- Granted authorities created: {}",
                                grantedAuthorities.stream().map(ga -> ga.getAuthority()).collect(Collectors.toList()));
                    }

                    var authentication = new UsernamePasswordAuthenticationToken(
                            username,
                            null,
                            grantedAuthorities
                    );

                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    if (isCongesEndpoint) {
                        logger.info("Authentication set in SecurityContext successfully");
                        logger.info("SecurityContext authentication: {}",
                                SecurityContextHolder.getContext().getAuthentication() != null ? "SET" : "NULL");
                    }
                } else {
                    if (isCongesEndpoint) {
                        logger.warn("Username or authorities is null - skipping authentication");
                        logger.warn("Username: {}, Authorities: {}", username, authorities);
                    }
                }
            } else {
                if (token != null && isCongesEndpoint) {
                    logger.warn("Token validation failed for token: {}", token.substring(0, Math.min(50, token.length())));
                } else if (isCongesEndpoint) {
                    logger.info("No token found in request");
                }
            }
        } catch (ExpiredJwtException ex) {
            logger.error("Token expired: {}", ex.getMessage());
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token expired");
            return;
        } catch (JwtException | IllegalArgumentException ex) {
            logger.error("Invalid token: {}", ex.getMessage());
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
            return;
        } catch (Exception ex) {
            logger.error("Unexpected error in JWT filter: {}", ex.getMessage(), ex);
        }

        chain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}