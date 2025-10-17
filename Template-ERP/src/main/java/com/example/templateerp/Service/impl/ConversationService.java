package com.example.templateerp.Service.impl;

import com.example.templateerp.Dtos.*;
import com.example.templateerp.Dtos.Requests.CreateConversationDto;
import com.example.templateerp.Dtos.Responses.ConversationResponseDto;
import com.example.templateerp.Dtos.Responses.MessageResponseDto;
import com.example.templateerp.dao.Entities.Conversation;
import com.example.templateerp.dao.Entities.Message;
import com.example.templateerp.dao.Entities.User;
import com.example.templateerp.dao.repositories.ConversationRepository;
import com.example.templateerp.dao.repositories.MessageRepository;
import com.example.templateerp.dao.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConversationService {
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;
    private final MessageRepository messageRepository;

    @Transactional(readOnly = true)
    public List<ConversationResponseDto> getUserConversations(Integer userId) {
        try {
            log.info("Fetching conversations for user: {}", userId);
            List<Conversation> conversations = conversationRepository.findConversationsByUserId(userId);
            log.info("Found {} conversations for user {}", conversations.size(), userId);

            return conversations.stream()
                    .map(this::convertToResponseDto)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error fetching conversations for user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Failed to fetch conversations", e);
        }
    }

    @Transactional(readOnly = true)
    public List<MessageResponseDto> getConversationMessages(Integer conversationId) {
        try {
            log.info("Fetching messages for conversation: {}", conversationId);
            List<Message> messages = messageRepository.findByConversationIdOrderByTimestampAsc(conversationId);
            log.info("Found {} messages for conversation {}", messages.size(), conversationId);

            return messages.stream()
                    .map(this::convertMessageToDto)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error fetching messages for conversation {}: {}", conversationId, e.getMessage());
            throw new RuntimeException("Failed to fetch messages", e);
        }
    }

    @Transactional
    public ConversationResponseDto createConversation(CreateConversationDto dto) {
        try {
            log.info("Creating conversation with participants: {}", dto.getParticipantIds());

            if (dto.getParticipantIds() == null || dto.getParticipantIds().isEmpty()) {
                throw new IllegalArgumentException("Participant IDs cannot be empty");
            }

            Conversation conversation = new Conversation();
            conversation.setGroup(dto.isGroup());
            conversation.setNom(dto.getNom());

            List<User> participants = userRepository.findAllById(dto.getParticipantIds());
            log.info("Found {} participants out of {} requested", participants.size(), dto.getParticipantIds().size());

            if (participants.size() != dto.getParticipantIds().size()) {
                throw new IllegalArgumentException("Some participant IDs were not found");
            }

            conversation.setParticipants(participants);

            Conversation savedConversation = conversationRepository.save(conversation);
            log.info("Saved conversation with ID: {}", savedConversation.getId());

            Conversation conversationWithParticipants = conversationRepository
                    .findByIdWithParticipants(savedConversation.getId())
                    .orElseThrow(() -> new RuntimeException("Failed to fetch created conversation"));

            return convertToResponseDto(conversationWithParticipants);
        } catch (Exception e) {
            log.error("Error creating conversation: {}", e.getMessage());
            throw new RuntimeException("Failed to create conversation", e);
        }
    }

    private ConversationResponseDto convertToResponseDto(Conversation conversation) {
        ConversationResponseDto dto = new ConversationResponseDto();
        dto.setId(conversation.getId());
        dto.setGroup(conversation.isGroup());
        dto.setNom(conversation.getNom());

        List<ParticipantDto> participantDtos = conversation.getParticipants().stream()
                .map(this::convertUserToParticipantDto)
                .collect(Collectors.toList());
        dto.setParticipants(participantDtos);

        return dto;
    }

    private ParticipantDto convertUserToParticipantDto(User user) {
        return new ParticipantDto(
                user.getId(),
                user.getNom(),
                user.getPrenom(),
                user.getEmail()
        );
    }

    private MessageResponseDto convertMessageToDto(Message message) {
        MessageResponseDto dto = new MessageResponseDto();
        dto.setId(message.getId());
        dto.setContent(message.getContent());
        dto.setTimestamp(message.getTimestamp());
        dto.setStatus(message.getStatus());
        dto.setExpediteur(convertUserToParticipantDto(message.getExpediteur()));
        return dto;
    }
}