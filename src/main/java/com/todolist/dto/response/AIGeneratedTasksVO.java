package com.todolist.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class AIGeneratedTasksVO {

    private String planSummary;
    private Integer estimatedTotalHours;
    private List<AITaskItem> tasks;

    @Data
    public static class AITaskItem {
        private Integer day;
        private String title;
        private String description;
        private String priority;
        private Integer estimatedMinutes;
        private List<String> tags;
        private String category;
    }
}
