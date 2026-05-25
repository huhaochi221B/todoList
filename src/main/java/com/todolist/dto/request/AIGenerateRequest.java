package com.todolist.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class AIGenerateRequest {

    @NotBlank(message = "Raw input is required")
    private String rawInput;

    @NotNull(message = "Duration days is required")
    private Integer durationDays;

    private Integer dailyMinutes;

    private String difficulty;

    private List<String> focusAreas;
}
