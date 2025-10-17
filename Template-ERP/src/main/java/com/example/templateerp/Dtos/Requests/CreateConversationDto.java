package com.example.templateerp.Dtos.Requests;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateConversationDto {
    private List<Integer> participantIds;
    private boolean isGroup;
    private String nom;
}