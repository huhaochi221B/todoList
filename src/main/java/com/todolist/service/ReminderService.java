package com.todolist.service;

import com.todolist.dto.request.ReminderCreateRequest;
import com.todolist.dto.request.ReminderUpdateRequest;
import com.todolist.dto.response.ReminderVO;

import java.util.List;

public interface ReminderService {

    ReminderVO createReminder(Long userId, ReminderCreateRequest request);

    ReminderVO updateReminder(Long userId, Long reminderId, ReminderUpdateRequest request);

    void cancelReminder(Long userId, Long reminderId);

    void deleteReminder(Long userId, Long reminderId);

    ReminderVO getReminder(Long userId, Long reminderId);

    List<ReminderVO> listReminders(Long userId, Long taskId, String status);
}
