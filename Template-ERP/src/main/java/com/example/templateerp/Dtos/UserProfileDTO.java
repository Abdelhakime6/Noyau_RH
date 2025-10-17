package com.example.templateerp.Dtos;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserProfileDTO {
    private Integer id;

    private String nom;

    private String prenom;

    private String email;

    private Integer userTypeId;

    private LocalDateTime createdAt;

    public UserProfileDTO(Integer id, String nom, String prenom, String email, String s, String type, LocalDateTime createdAt) {
    }
}
