package com.todolist.dto.deepseek;

import lombok.Data;

import java.util.List;

@Data
public class DeepSeekResponse {

    private String id;
    private List<Choice> choices;

    @Data
    public static class Choice {
        private int index;
        private MessageData message;
        private String finishReason;
    }

    @Data
    public static class MessageData {
        private String role;
        private String content;
    }
}
