package com.example.templateerp.Dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageDto {
    private Integer expId;
    private Integer conversationId;
    private String content;

    @Override
    public String toString() {
        return "ChatMessageDto{expId=" + expId + ", conversationId=" + conversationId + ", content='" + content + "'}";
    }
}

