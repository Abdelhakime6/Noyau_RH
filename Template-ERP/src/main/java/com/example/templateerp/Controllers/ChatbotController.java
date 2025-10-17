package com.example.templateerp.Controllers;


import com.example.templateerp.Dtos.ConversationHistory;
import com.example.templateerp.Dtos.Requests.ChatMessageRequest;
import com.example.templateerp.Dtos.Responses.ChatMessageResponse;
import com.example.templateerp.Service.impl.ChatbotService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@PreAuthorize("hasAuthority('CHATBOT_ACCESS')")
@RequestMapping("/api/chatbot")
public class ChatbotController {

    private final ChatbotService chatbotService;

    public ChatbotController(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @PostMapping("/chat")
    public ResponseEntity<?> sendMessage(@Valid @RequestBody ChatMessageRequest request) {
        try {
          ChatMessageResponse response = chatbotService.sendMessage(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to process message");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/conversation/{sessionId}")
    public ResponseEntity<?> getConversationHistory(@PathVariable String sessionId) {
        try {
           ConversationHistory history = chatbotService.getConversationHistory(sessionId);
            if (history == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Conversation not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch conversation history");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @DeleteMapping("/conversation/{sessionId}")
    public ResponseEntity<?> deleteConversation(@PathVariable String sessionId) {
        try {
            chatbotService.deleteConversation(sessionId);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Conversation deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to delete conversation");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("service", "healthy");
        response.put("chatbot_api", chatbotService.isHealthy() ? "healthy" : "unhealthy");
        return ResponseEntity.ok(response);
    }
}
