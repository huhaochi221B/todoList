package com.todolist.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlanVO {

    private Long id;
    private String title;
    private String rawInput;
    private String status;
    private Integer totalTasks;
    private Integer completedTasks;
    private Integer durationDays;
    private Double completionPercent;
    private List<PlanGroupVO> groups;
    private List<TaskVO> tasks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
