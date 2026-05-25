package com.todolist.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.todolist.dto.request.TaskCreateRequest;
import com.todolist.dto.request.TaskUpdateRequest;
import com.todolist.dto.response.TaskStatisticsResponse;
import com.todolist.dto.response.TaskVO;
import com.todolist.entity.Task;

import java.util.List;

public interface TaskService {

    TaskVO createTask(Long userId, TaskCreateRequest request);

    TaskVO updateTask(Long userId, Long taskId, TaskUpdateRequest request);

    void deleteTask(Long userId, Long taskId);

    TaskVO getTask(Long userId, Long taskId);

    IPage<TaskVO> listTasks(Long userId, String status, String priority, Long planId,
                            String keyword, int page, int size, String sortBy, String sortOrder);

    TaskVO updateTaskStatus(Long userId, Long taskId, String status);

    TaskStatisticsResponse getStatistics(Long userId, Long planId);

    List<TaskVO> getTodayTasks(Long userId);

    List<TaskVO> getUpcomingTasks(Long userId, int days);

    void batchInsert(List<Task> tasks);
}
