package com.todolist.dto.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReminderMessage implements Serializable {

    private Long reminderId;
    private Long userId;
    private Long taskId;
    private String taskTitle;
    private String message;
    private LocalDateTime scheduledTime;
    private int retryCount;
}
