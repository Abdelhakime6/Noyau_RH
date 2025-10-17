package com.example.templateerp.Dtos;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
public class ConversationHistory {

    @JsonProperty("session_id")
    private String sessionId;

    private List<Map<String, Object>> messages;

    public ConversationHistory() {}

    public ConversationHistory(String sessionId, List<Map<String, Object>> messages) {
        this.sessionId = sessionId;
        this.messages = messages;
    }


}