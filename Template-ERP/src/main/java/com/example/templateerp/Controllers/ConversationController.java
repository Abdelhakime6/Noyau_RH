package com.example.templateerp.Controllers;

import com.example.templateerp.Dtos.*;
import com.example.templateerp.Dtos.Requests.CreateConversationDto;
import com.example.templateerp.Dtos.Responses.ConversationResponseDto;
import com.example.templateerp.Dtos.Responses.MessageResponseDto;
import com.example.templateerp.Service.impl.AdminUsersManagementService;
import com.example.templateerp.Service.impl.ConversationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@PreAuthorize("hasAuthority('CONVERSATIONS_ACCESS')")
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
@Slf4j
public class ConversationController {
    private final ConversationService conversationService;
    private final AdminUsersManagementService usersManagementService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ConversationResponseDto>> getUserConversations(@PathVariable Integer userId) {
        try {
            log.info("Getting conversations for user: {}", userId);
            List<ConversationResponseDto> conversations = conversationService.getUserConversations(userId);
            return ResponseEntity.ok(conversations);
        } catch (Exception e) {
            log.error("Error getting conversations for user {}: {}", userId, e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{conversationId}/messages")
    public ResponseEntity<List<MessageResponseDto>> getConversationMessages(@PathVariable Integer conversationId) {
        try {
            log.info("Getting messages for conversation: {}", conversationId);
            List<MessageResponseDto> messages = conversationService.getConversationMessages(conversationId);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            log.error("Error getting messages for conversation {}: {}", conversationId, e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/create")
    public ResponseEntity<ConversationResponseDto> createConversation(@RequestBody CreateConversationDto dto) {
        try {
            log.info("Creating conversation with DTO: {}", dto);
            ConversationResponseDto conversation = conversationService.createConversation(dto);
            log.info("Successfully created conversation with ID: {}", conversation.getId());
            return ResponseEntity.ok(conversation);
        } catch (IllegalArgumentException e) {
            log.error("Invalid request for creating conversation: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Error creating conversation: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        try {
            List<UserDto> users = usersManagementService.getAllUsers();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            log.error("Error getting all users: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }
}