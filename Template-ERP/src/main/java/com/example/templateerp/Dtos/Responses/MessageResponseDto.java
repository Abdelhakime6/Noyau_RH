package com.example.templateerp.Dtos.Responses;

import com.example.templateerp.Dtos.ParticipantDto;
import com.example.templateerp.dao.enums.MessageStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageResponseDto {
    private Integer id;
    private ParticipantDto expediteur;
    private String content;
    private LocalDateTime timestamp;
    private MessageStatus status;
}