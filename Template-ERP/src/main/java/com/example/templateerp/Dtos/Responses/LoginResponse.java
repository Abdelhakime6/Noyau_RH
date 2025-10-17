package com.example.templateerp.Dtos.Responses;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {
    private String token;
    private Integer id;
    private String email;
    private String nom;
    private String prenom;
    private Integer profileTypeId;
    private List<String> permissions;
    private Long expiresIn;
}