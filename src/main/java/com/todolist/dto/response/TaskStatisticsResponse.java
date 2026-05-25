package com.todolist.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskStatisticsResponse {

    private long total;
    private long pending;
    private long inProgress;
    private long completed;
    private long cancelled;
}
