package com.example.templateerp.Service.impl;



import com.example.templateerp.Dtos.ConversationHistory;
import com.example.templateerp.Dtos.Requests.ChatMessageRequest;
import com.example.templateerp.Dtos.Responses.ChatMessageResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

@Service
public class ChatbotService {

    private final RestTemplate restTemplate;

    @Value("${chatbot.api.base-url:http://localhost:8000}")
    private String chatbotApiBaseUrl;

    public ChatbotService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public ChatMessageResponse sendMessage(ChatMessageRequest request) {
        try {
            String url = chatbotApiBaseUrl + "/chat";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<ChatMessageRequest> entity = new HttpEntity<>(request, headers);

            ResponseEntity<ChatMessageResponse> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    ChatMessageResponse.class
            );

            return response.getBody();

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            throw new RuntimeException("Error communicating with chatbot API: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error: " + e.getMessage(), e);
        }
    }

    public ConversationHistory getConversationHistory(String sessionId) {
        try {
            String url = chatbotApiBaseUrl + "/conversation/" + sessionId;

            ResponseEntity<ConversationHistory> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    ConversationHistory.class
            );

            return response.getBody();

        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                return null;
            }
            throw new RuntimeException("Error fetching conversation history: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error: " + e.getMessage(), e);
        }
    }

    public void deleteConversation(String sessionId) {
        try {
            String url = chatbotApiBaseUrl + "/conversation/" + sessionId;

            restTemplate.exchange(
                    url,
                    HttpMethod.DELETE,
                    null,
                    Void.class
            );

        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() != HttpStatus.NOT_FOUND) {
                throw new RuntimeException("Error deleting conversation: " + e.getMessage(), e);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error: " + e.getMessage(), e);
        }
    }

    public boolean isHealthy() {
        try {
            String url = chatbotApiBaseUrl + "/health";
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return response.getStatusCode() == HttpStatus.OK;
        } catch (Exception e) {
            return false;
        }
    }
}


