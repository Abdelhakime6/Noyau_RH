
package com.example.templateerp.Dtos.Responses;

import com.example.templateerp.Dtos.ParticipantDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversationResponseDto {
    private Integer id;
    private boolean isGroup;
    private String nom;
    private List<ParticipantDto> participants;
}



// CreateConversationDto.java (if you don't have it)


// MessageResponseDto.java


// ===== ENTITIES =====

// Conversation.java


// Message.java


// User.java (keep your existing one, just make sure it has JsonIgnore on sensitive fields)


// ===== REPOSITORIES =====

// ConversationRepository.java


// MessageRepository.java

// ===== SERVICE =====

// ConversationService.java


// ===== CONTROLLER =====

// ConversationController.java
