package com.todolist.dto.request;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class TaskUpdateRequest {

    private String title;
    private String description;
    private String status;
    private String priority;
    private Integer estimatedMin;
    private LocalDate dueDate;
    private List<String> tags;
}
