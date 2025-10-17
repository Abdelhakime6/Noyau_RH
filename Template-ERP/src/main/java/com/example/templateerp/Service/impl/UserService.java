package com.example.templateerp.Service.impl;


import com.example.templateerp.Dtos.ChangePasswordDTO;
import com.example.templateerp.Dtos.UserProfileDTO;
import com.example.templateerp.dao.Entities.User;
import com.example.templateerp.dao.repositories.UserRepository;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserProfileDTO getUserProfile(Integer userId) {
        User user = userRepository.findById(userId).orElseThrow();
        return new UserProfileDTO(
                user.getId(),
                user.getNom(),
                user.getPrenom(),
                user.getEmail(),
                user.getNom() + " " + user.getPrenom(),
                user.getProfileType().getType(),
                user.getCreatedAt()
        );
    }

    public void updateProfile(Integer userId, UserProfileDTO dto) {
        User user = userRepository.findById(userId).orElseThrow();
        user.setNom(dto.getNom());
        user.setPrenom(dto.getPrenom());
        userRepository.save(user);
    }

    public void changePassword(Integer userId, ChangePasswordDTO dto) throws BadRequestException {
        User user = userRepository.findById(userId).orElseThrow();

        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
    }

    public Integer getUserIdByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(User::getId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}