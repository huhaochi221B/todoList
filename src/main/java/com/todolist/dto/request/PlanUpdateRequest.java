package com.todolist.dto.request;

import lombok.Data;

@Data
public class PlanUpdateRequest {

    private String title;
    private Integer durationDays;
}
