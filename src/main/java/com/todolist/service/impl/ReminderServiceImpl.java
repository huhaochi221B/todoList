package com.todolist.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.todolist.constant.RabbitMQConstants;
import com.todolist.dto.message.ReminderMessage;
import com.todolist.dto.request.ReminderCreateRequest;
import com.todolist.dto.request.ReminderUpdateRequest;
import com.todolist.dto.response.ReminderVO;
import com.todolist.entity.Reminder;
import com.todolist.entity.Task;
import com.todolist.enums.ReminderStatus;
import com.todolist.exception.BusinessException;
import com.todolist.exception.ResourceNotFoundException;
import com.todolist.mapper.ReminderMapper;
import com.todolist.mapper.TaskMapper;
import com.todolist.service.ReminderService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReminderServiceImpl implements ReminderService {

    private final ReminderMapper reminderMapper;
    private final TaskMapper taskMapper;
    private final RabbitTemplate rabbitTemplate;

    public ReminderServiceImpl(ReminderMapper reminderMapper,
                               TaskMapper taskMapper,
                               RabbitTemplate rabbitTemplate) {
        this.reminderMapper = reminderMapper;
        this.taskMapper = taskMapper;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    @Transactional
    public ReminderVO createReminder(Long userId, ReminderCreateRequest request) {
        // Validate task ownership
        Task task = taskMapper.selectById(request.getTaskId());
        if (task == null || !task.getUserId().equals(userId)) {
            throw new BusinessException(3002, "Task not found");
        }

        // Validate remind_at is in the future
        if (request.getRemindAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException(4003, "Reminder time must be in the future");
        }

        // Create reminder record
        Reminder reminder = new Reminder();
        reminder.setUserId(userId);
        reminder.setTaskId(request.getTaskId());
        reminder.setRemindAt(request.getRemindAt());
        reminder.setMessage(request.getMessage());
        reminder.setStatus(ReminderStatus.PENDING.name());
        reminder.setDeliveryMethod("PUSH");
        reminder.setRetryCount(0);
        reminderMapper.insert(reminder);

        // Send delayed message to RabbitMQ
        ReminderMessage msg = ReminderMessage.builder()
                .reminderId(reminder.getId())
                .userId(userId)
                .taskId(task.getId())
                .taskTitle(task.getTitle())
                .message(request.getMessage())
                .scheduledTime(request.getRemindAt())
                .retryCount(0)
                .build();

        long delay = Duration.between(LocalDateTime.now(), request.getRemindAt()).toMillis();

        rabbitTemplate.convertAndSend(
                RabbitMQConstants.REMINDER_EXCHANGE,
                RabbitMQConstants.REMINDER_ROUTING_KEY,
                msg,
                message -> {
                    message.getMessageProperties().setDelayLong(delay);
                    return message;
                }
        );

        return toVO(reminder, task.getTitle());
    }

    @Override
    @Transactional
    public ReminderVO updateReminder(Long userId, Long reminderId, ReminderUpdateRequest request) {
        Reminder reminder = getReminderEntity(userId, reminderId);

        if (!ReminderStatus.PENDING.name().equals(reminder.getStatus())) {
            throw new BusinessException(4003, "Only PENDING reminders can be updated");
        }

        if (request.getRemindAt() != null) {
            if (request.getRemindAt().isBefore(LocalDateTime.now())) {
                throw new BusinessException(4003, "Reminder time must be in the future");
            }
            reminder.setRemindAt(request.getRemindAt());
        }
        if (request.getMessage() != null) {
            reminder.setMessage(request.getMessage());
        }
        reminderMapper.updateById(reminder);

        Task task = taskMapper.selectById(reminder.getTaskId());
        String taskTitle = task != null ? task.getTitle() : "";

        return toVO(reminder, taskTitle);
    }

    @Override
    @Transactional
    public void cancelReminder(Long userId, Long reminderId) {
        Reminder reminder = getReminderEntity(userId, reminderId);

        if (!ReminderStatus.PENDING.name().equals(reminder.getStatus())) {
            throw new BusinessException(4003, "Reminder is already " + reminder.getStatus());
        }

        reminder.setStatus(ReminderStatus.CANCELLED.name());
        reminderMapper.updateById(reminder);
    }

    @Override
    @Transactional
    public void deleteReminder(Long userId, Long reminderId) {
        Reminder reminder = getReminderEntity(userId, reminderId);
        if (ReminderStatus.PENDING.name().equals(reminder.getStatus())) {
            reminder.setStatus(ReminderStatus.CANCELLED.name());
            reminderMapper.updateById(reminder);
        }
        reminderMapper.deleteById(reminderId);
    }

    @Override
    public ReminderVO getReminder(Long userId, Long reminderId) {
        Reminder reminder = getReminderEntity(userId, reminderId);
        Task task = taskMapper.selectById(reminder.getTaskId());
        String taskTitle = task != null ? task.getTitle() : "";
        return toVO(reminder, taskTitle);
    }

    @Override
    public List<ReminderVO> listReminders(Long userId, Long taskId, String status) {
        LambdaQueryWrapper<Reminder> wrapper = new LambdaQueryWrapper<Reminder>()
                .eq(Reminder::getUserId, userId);

        if (taskId != null) {
            wrapper.eq(Reminder::getTaskId, taskId);
        }
        if (status != null) {
            wrapper.eq(Reminder::getStatus, status);
        }
        wrapper.orderByDesc(Reminder::getCreatedAt);

        return reminderMapper.selectList(wrapper).stream()
                .map(r -> {
                    Task task = taskMapper.selectById(r.getTaskId());
                    String taskTitle = task != null ? task.getTitle() : "";
                    return toVO(r, taskTitle);
                })
                .collect(Collectors.toList());
    }

    private Reminder getReminderEntity(Long userId, Long reminderId) {
        Reminder reminder = reminderMapper.selectById(reminderId);
        if (reminder == null || !reminder.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Reminder", reminderId);
        }
        return reminder;
    }

    private ReminderVO toVO(Reminder reminder, String taskTitle) {
        return ReminderVO.builder()
                .id(reminder.getId())
                .taskId(reminder.getTaskId())
                .taskTitle(taskTitle)
                .remindAt(reminder.getRemindAt())
                .message(reminder.getMessage())
                .status(reminder.getStatus())
                .deliveryMethod(reminder.getDeliveryMethod())
                .sentAt(reminder.getSentAt())
                .createdAt(reminder.getCreatedAt())
                .build();
    }
}
