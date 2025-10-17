package com.example.templateerp.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtFilter jwtFilter) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/ws/**").permitAll()
                        .requestMatchers("/app/**").permitAll()
                        .requestMatchers("/topic/**").permitAll()
                        .requestMatchers("/api/settings/**").authenticated()

                        .requestMatchers("/api/chatbot/**").hasAuthority("CHATBOT_ACCESS")
                        .requestMatchers("/api/contracts/**").hasAuthority("CONTRACTS_ACCESS")
                        .requestMatchers("/api/conversations/**").hasAuthority("CONVERSATIONS_ACCESS")
                        .requestMatchers("/api/department/**").hasAuthority("DEPARTMENTS_ACCESS")

                        // Keep existing role-based restrictions
                        .requestMatchers("/api/admin/**").hasAuthority("ADMIN")
                        .requestMatchers("/api/hr/**").hasAuthority("HR")
                        .requestMatchers("/api/employee/**").hasAuthority("EMPLOYEE")


                        .requestMatchers("api/payroll/hr/**").hasAuthority("PAYROLL_ACCESS")
                        .requestMatchers("/api/absence-justifications/**").hasAuthority("ABSENCES_ACCESS")
                        .requestMatchers("/api/absences/**").hasAuthority("ABSENCES_ACCESS")
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/api/employee-profile/**").hasAuthority("EMPLOYEE_PROFILES_ACCESS")
                        .requestMatchers("/api/conges/**").hasAuthority("LEAVE_ACCESS")
                        .requestMatchers("/api/position").hasAuthority("DEPARTMENTS_ACCESS")

                        .anyRequest().authenticated()
                )
                .headers(headers -> headers
                        .defaultsDisabled()
                        .cacheControl(cache -> {})
                        .frameOptions(frame -> frame.disable())
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        configuration.setAllowedMethods(Arrays.asList("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
