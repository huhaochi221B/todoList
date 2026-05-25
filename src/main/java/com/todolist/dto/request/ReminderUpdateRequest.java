package com.todolist.dto.request;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReminderUpdateRequest {

    private LocalDateTime remindAt;
    private String message;
}
