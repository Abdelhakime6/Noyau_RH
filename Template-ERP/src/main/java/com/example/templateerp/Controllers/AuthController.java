package com.example.templateerp.Controllers;

import com.example.templateerp.Dtos.Requests.LoginRequest;
import com.example.templateerp.Dtos.Responses.LoginResponse;
import com.example.templateerp.Service.impl.LogService;
import com.example.templateerp.config.security.JwtUtil;
import com.example.templateerp.config.security.UserDetailsImpl;
import com.example.templateerp.dao.Entities.User;
import com.example.templateerp.dao.repositories.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private LogService logService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail()).orElseThrow(()->new RuntimeException("Utilisateur introuvable"));

        if (user == null || !passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("error", "Invalid credentials")
            );
        }

        UserDetailsImpl userDetails = UserDetailsImpl.build(user);
        String token = jwtUtil.generateToken(userDetails.getUsername(), userDetails.getAuthorities());

        LoginResponse response = new LoginResponse(
                token,
                user.getId(),
                user.getEmail(),
                user.getNom(),
                user.getPrenom(),
                user.getUserTypeId(),
                userDetails.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toList()),
                3600L
        );

        logService.log("USER_LOGIN",
                "User " + user.getEmail() + " LOGGED IN "
                       );

        return ResponseEntity.ok(response);
    }

}