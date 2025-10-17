package com.example.templateerp.Controllers;

import com.example.templateerp.Dtos.UserProfileDTO;
import com.example.templateerp.Dtos.ChangePasswordDTO;
import com.example.templateerp.Service.impl.UserService;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    @Autowired
    private UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<UserProfileDTO> getProfile(Authentication auth) {
        Integer userId = getCurrentUserId(auth);
        return ResponseEntity.ok(userService.getUserProfile(userId));
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody UserProfileDTO dto, Authentication auth) {
        Integer userId = getCurrentUserId(auth);
        userService.updateProfile(userId, dto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordDTO dto, Authentication auth) throws BadRequestException {
        Integer userId = getCurrentUserId(auth);
        userService.changePassword(userId, dto);
        return ResponseEntity.ok().build();
    }

    private Integer getCurrentUserId(Authentication auth) {
        String email = auth.getName();

        return userService.getUserIdByEmail(email);
    }
}