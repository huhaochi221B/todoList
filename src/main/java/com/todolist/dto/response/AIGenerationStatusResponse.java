package com.todolist.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AIGenerationStatusResponse {

    private Long planId;
    private String status;
    private Integer totalTasks;
    private Integer estimatedTotalHours;
}
