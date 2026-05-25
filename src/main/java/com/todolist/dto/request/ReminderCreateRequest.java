package com.todolist.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReminderCreateRequest {

    @NotNull(message = "Task ID is required")
    private Long taskId;

    @NotNull(message = "Remind time is required")
    private LocalDateTime remindAt;

    @NotBlank(message = "Message is required")
    @Size(max = 500, message = "Message must be at most 500 characters")
    private String message;
}
