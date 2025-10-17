package com.example.templateerp.Dtos;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversationDto {
    private Integer id;
    private boolean isGroup;
    private String nom;
    private List<UserDto> participants;
}