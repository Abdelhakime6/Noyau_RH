package com.example.templateerp.Dtos.Responses;



import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ChatMessageResponse {

    private String response;

    @JsonProperty("session_id")
    private String sessionId;

    private String timestamp;

    public ChatMessageResponse() {}

    public ChatMessageResponse(String response, String sessionId, String timestamp) {
        this.response = response;
        this.sessionId = sessionId;
        this.timestamp = timestamp;
    }


}


