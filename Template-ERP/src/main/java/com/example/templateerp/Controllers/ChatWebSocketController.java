package com.example.templateerp.Controllers;

import com.example.templateerp.Dtos.ChatMessageDto;
import com.example.templateerp.Dtos.Responses.MessageResponseDto;
import com.example.templateerp.Dtos.ParticipantDto;
import com.example.templateerp.dao.Entities.Conversation;
import com.example.templateerp.dao.Entities.Message;
import com.example.templateerp.dao.Entities.User;
import com.example.templateerp.dao.enums.MessageStatus;
import com.example.templateerp.dao.repositories.ConversationRepository;
import com.example.templateerp.dao.repositories.MessageRepository;
import com.example.templateerp.dao.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Controller
@PreAuthorize("hasAuthority('CONVERSATIONS_ACCESS')")
@RequiredArgsConstructor
@Slf4j
public class ChatWebSocketController {
    private final SimpMessagingTemplate messagingTemplate;
    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;

    @MessageMapping("/chat/send")
    @Transactional
    public void sendMessage(@Payload ChatMessageDto messageDto) {
        try {
            log.info("Received WebSocket message: {}", messageDto);

            // Validate and fetch entities
            Conversation conversation = conversationRepository.findById(messageDto.getConversationId())
                    .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));

            User expediteur = userRepository.findById(messageDto.getExpId())
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));

            // Validate user is participant
            boolean isParticipant = conversation.getParticipants().stream()
                    .anyMatch(p -> p.getId().equals(messageDto.getExpId()));

            if (!isParticipant) {
                log.error("User {} is not a participant in conversation {}", messageDto.getExpId(), messageDto.getConversationId());
                return;
            }

            // Create and save message
            Message message = new Message();
            message.setConversation(conversation);
            message.setExpediteur(expediteur);
            message.setContent(messageDto.getContent());
            message.setTimestamp(LocalDateTime.now());
            message.setStatus(MessageStatus.SENT);

            Message savedMessage = messageRepository.save(message);
            log.info("Message saved to database with ID: {}", savedMessage.getId());

            // Convert to response DTO
            MessageResponseDto responseDto = convertToResponseDto(savedMessage);

            // Broadcast to all conversation participants
            messagingTemplate.convertAndSend(
                    "/topic/conversations/" + messageDto.getConversationId(),
                    responseDto
            );

            log.info("Message broadcasted to /topic/conversations/{}", messageDto.getConversationId());
        } catch (Exception e) {
            log.error("Error processing WebSocket message: {}", e.getMessage());
        }
    }

    private MessageResponseDto convertToResponseDto(Message message) {
        MessageResponseDto dto = new MessageResponseDto();
        dto.setId(message.getId());
        dto.setContent(message.getContent());
        dto.setTimestamp(message.getTimestamp());
        dto.setStatus(message.getStatus());

        // Convert expediteur
        ParticipantDto expediteurDto = new ParticipantDto();
        expediteurDto.setId(message.getExpediteur().getId());
        expediteurDto.setNom(message.getExpediteur().getNom());
        expediteurDto.setPrenom(message.getExpediteur().getPrenom());
        expediteurDto.setEmail(message.getExpediteur().getEmail());
        dto.setExpediteur(expediteurDto);

        return dto;
    }
}