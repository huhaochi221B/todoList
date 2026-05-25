package com.todolist.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReminderVO {

    private Long id;
    private Long taskId;
    private String taskTitle;
    private LocalDateTime remindAt;
    private String message;
    private String status;
    private String deliveryMethod;
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;
}
