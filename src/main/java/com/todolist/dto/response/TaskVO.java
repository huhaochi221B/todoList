package com.todolist.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskVO {

    private Long id;
    private Long planId;
    private Long groupId;
    private String planTitle;
    private String title;
    private String description;
    private String status;
    private String priority;
    private Integer estimatedMin;
    private LocalDate dueDate;
    private Integer sortOrder;
    private Boolean aiGenerated;
    private List<String> tags;
    private ReminderVO upcomingReminder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
