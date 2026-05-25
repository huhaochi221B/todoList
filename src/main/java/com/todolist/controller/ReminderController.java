package com.todolist.controller;

import com.todolist.dto.request.ReminderCreateRequest;
import com.todolist.dto.request.ReminderUpdateRequest;
import com.todolist.dto.response.ApiResponse;
import com.todolist.dto.response.ReminderVO;
import com.todolist.service.ReminderService;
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
@RequestMapping("/api/reminders")
public class ReminderController {

    private final ReminderService reminderService;

    public ReminderController(ReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @PostMapping
    public ApiResponse<ReminderVO> createReminder(@Valid @RequestBody ReminderCreateRequest request) {
        Long userId = getCurrentUserId();
        return ApiResponse.success(reminderService.createReminder(userId, request));
    }

    @GetMapping
    public ApiResponse<List<ReminderVO>> listReminders(
            @RequestParam(required = false) Long taskId,
            @RequestParam(required = false) String status) {
        Long userId = getCurrentUserId();
        return ApiResponse.success(reminderService.listReminders(userId, taskId, status));
    }

    @GetMapping("/{id}")
    public ApiResponse<ReminderVO> getReminder(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        return ApiResponse.success(reminderService.getReminder(userId, id));
    }

    @PutMapping("/{id}")
    public ApiResponse<ReminderVO> updateReminder(@PathVariable Long id,
                                                  @Valid @RequestBody ReminderUpdateRequest request) {
        Long userId = getCurrentUserId();
        return ApiResponse.success(reminderService.updateReminder(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> deleteReminder(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        reminderService.deleteReminder(userId, id);
        return ApiResponse.success("Reminder deleted", null);
    }

    @PatchMapping("/{id}/cancel")
    public ApiResponse<?> cancelReminder(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        reminderService.cancelReminder(userId, id);
        return ApiResponse.success("Reminder cancelled", null);
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Long) auth.getDetails();
    }
}
