package com.todolist.dto.deepseek;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DeepSeekRequest {

    private String model;
    private Double temperature;
    private Integer maxTokens;
    private Map<String, String> responseFormat;
    private List<Message> messages;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Message {
        private String role;
        private String content;

        public static Message of(String role, String content) {
            return Message.builder().role(role).content(content).build();
        }
    }
}
