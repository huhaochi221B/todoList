package com.todolist.dto.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AIGenerateMessage implements Serializable {

    private Long planId;
    private Long userId;
    private String rawInput;
    private String prompt;
    private int retryCount;
}
