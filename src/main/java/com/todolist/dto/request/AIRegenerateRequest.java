package com.todolist.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AIRegenerateRequest {

    @NotNull(message = "Plan ID is required")
    private Long planId;

    @NotBlank(message = "Raw input is required")
    private String rawInput;

    private Integer durationDays;
}
