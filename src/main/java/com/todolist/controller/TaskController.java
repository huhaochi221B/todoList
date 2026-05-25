package com.todolist.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.todolist.dto.request.TaskCreateRequest;
import com.todolist.dto.request.TaskStatusUpdateRequest;
import com.todolist.dto.request.TaskUpdateRequest;
import com.todolist.dto.response.ApiResponse;
import com.todolist.dto.response.TaskStatisticsResponse;
import com.todolist.dto.response.TaskVO;
import com.todolist.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ApiResponse<TaskVO> createTask(@Valid @RequestBody TaskCreateRequest request) {
        Long userId = getCurrentUserId();
        return ApiResponse.success(taskService.createTask(userId, request));
    }

    @GetMapping
    public ApiResponse<IPage<TaskVO>> listTasks(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) Long planId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "sortOrder") String sortBy,
            @RequestParam(defaultValue = "asc") String sortOrder) {
        Long userId = getCurrentUserId();
        return ApiResponse.success(taskService.listTasks(
                userId, status, priority, planId, keyword, page, size, sortBy, sortOrder));
    }

    @GetMapping("/{id}")
    public ApiResponse<TaskVO> getTask(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        return ApiResponse.success(taskService.getTask(userId, id));
    }

    @PutMapping("/{id}")
    public ApiResponse<TaskVO> updateTask(@PathVariable Long id,
                                          @Valid @RequestBody TaskUpdateRequest request) {
        Long userId = getCurrentUserId();
        return ApiResponse.success(taskService.updateTask(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> deleteTask(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        taskService.deleteTask(userId, id);
        return ApiResponse.success("Task deleted", null);
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<TaskVO> updateTaskStatus(@PathVariable Long id,
                                                @Valid @RequestBody TaskStatusUpdateRequest request) {
        Long userId = getCurrentUserId();
        return ApiResponse.success(taskService.updateTaskStatus(userId, id, request.getStatus()));
    }

    @GetMapping("/statistics")
    public ApiResponse<TaskStatisticsResponse> getStatistics(
            @RequestParam(required = false) Long planId) {
        Long userId = getCurrentUserId();
        return ApiResponse.success(taskService.getStatistics(userId, planId));
    }

    @GetMapping("/today")
    public ApiResponse<List<TaskVO>> getTodayTasks() {
        Long userId = getCurrentUserId();
        return ApiResponse.success(taskService.getTodayTasks(userId));
    }

    @GetMapping("/upcoming")
    public ApiResponse<List<TaskVO>> getUpcomingTasks(
            @RequestParam(defaultValue = "7") int days) {
        Long userId = getCurrentUserId();
        return ApiResponse.success(taskService.getUpcomingTasks(userId, days));
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Long) auth.getDetails();
    }
}
