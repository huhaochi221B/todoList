package com.todolist.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.todolist.constant.RedisConstants;
import com.todolist.dto.request.TaskCreateRequest;
import com.todolist.dto.request.TaskUpdateRequest;
import com.todolist.dto.response.ReminderVO;
import com.todolist.dto.response.TaskStatisticsResponse;
import com.todolist.dto.response.TaskVO;
import com.todolist.entity.Plan;
import com.todolist.entity.Reminder;
import com.todolist.entity.Task;
import com.todolist.enums.Priority;
import com.todolist.enums.TaskStatus;
import com.todolist.exception.BusinessException;
import com.todolist.exception.ResourceNotFoundException;
import com.todolist.mapper.PlanMapper;
import com.todolist.mapper.ReminderMapper;
import com.todolist.mapper.TaskMapper;
import com.todolist.service.TaskService;
import com.todolist.utils.RedisUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskMapper taskMapper;
    private final PlanMapper planMapper;
    private final ReminderMapper reminderMapper;
    private final RedisUtils redisUtils;

    public TaskServiceImpl(TaskMapper taskMapper,
                           PlanMapper planMapper,
                           ReminderMapper reminderMapper,
                           RedisUtils redisUtils) {
        this.taskMapper = taskMapper;
        this.planMapper = planMapper;
        this.reminderMapper = reminderMapper;
        this.redisUtils = redisUtils;
    }

    @Override
    @Transactional
    public TaskVO createTask(Long userId, TaskCreateRequest request) {
        Task task = new Task();
        task.setUserId(userId);
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(TaskStatus.PENDING.name());
        task.setPriority(request.getPriority() != null ? request.getPriority() : Priority.MEDIUM.name());
        task.setEstimatedMin(request.getEstimatedMin());
        task.setDueDate(request.getDueDate());
        task.setAiGenerated(false);
        task.setSortOrder(0);

        if (request.getTags() != null && !request.getTags().isEmpty()) {
            task.setTags(String.join(",", request.getTags()));
        }

        if (request.getPlanId() != null) {
            if (!planMapper.exists(new LambdaQueryWrapper<Plan>()
                    .eq(Plan::getId, request.getPlanId())
                    .eq(Plan::getUserId, userId))) {
                throw new ResourceNotFoundException("Plan", request.getPlanId());
            }
            task.setPlanId(request.getPlanId());
        }

        taskMapper.insert(task);
        clearTaskCache(userId);

        return toVO(task);
    }

    @Override
    @Transactional
    public TaskVO updateTask(Long userId, Long taskId, TaskUpdateRequest request) {
        Task task = getTaskEntity(userId, taskId);

        if (request.getTitle() != null) {
            task.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }
        if (request.getEstimatedMin() != null) {
            task.setEstimatedMin(request.getEstimatedMin());
        }
        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }
        if (request.getTags() != null) {
            task.setTags(request.getTags().isEmpty() ? null : String.join(",", request.getTags()));
        }

        taskMapper.updateById(task);
        clearTaskCache(userId);

        return toVO(task);
    }

    @Override
    @Transactional
    public void deleteTask(Long userId, Long taskId) {
        Task task = getTaskEntity(userId, taskId);
        taskMapper.deleteById(task.getId());
        clearTaskCache(userId);
    }

    @Override
    public TaskVO getTask(Long userId, Long taskId) {
        // Check cache
        String cacheKey = RedisConstants.TASK_DETAIL_PREFIX + taskId;
        TaskVO cached = (TaskVO) redisUtils.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        Task task = getTaskEntity(userId, taskId);
        TaskVO vo = toVO(task);
        redisUtils.set(cacheKey, vo, RedisConstants.TASK_DETAIL_TTL, java.util.concurrent.TimeUnit.SECONDS);
        return vo;
    }

    @Override
    public IPage<TaskVO> listTasks(Long userId, String status, String priority, Long planId,
                                   String keyword, int page, int size, String sortBy, String sortOrder) {
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<Task>()
                .eq(Task::getUserId, userId);

        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(Task::getStatus, status);
        }
        if (StrUtil.isNotBlank(priority)) {
            wrapper.eq(Task::getPriority, priority);
        }
        if (planId != null) {
            wrapper.eq(Task::getPlanId, planId);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(Task::getTitle, keyword)
                    .or().like(Task::getDescription, keyword));
        }

        // Sort
        boolean isAsc = "asc".equalsIgnoreCase(sortOrder);
        if (StrUtil.isNotBlank(sortBy)) {
            wrapper.orderBy(true, isAsc,
                    switch (sortBy) {
                        case "dueDate" -> Task::getDueDate;
                        case "priority" -> Task::getPriority;
                        case "status" -> Task::getStatus;
                        case "createdAt" -> Task::getCreatedAt;
                        default -> Task::getSortOrder;
                    });
        } else {
            wrapper.orderByAsc(Task::getSortOrder);
        }

        Page<Task> pageParam = new Page<>(page, size);
        IPage<Task> taskPage = taskMapper.selectPage(pageParam, wrapper);

        return taskPage.convert(this::toVO);
    }

    @Override
    @Transactional
    public TaskVO updateTaskStatus(Long userId, Long taskId, String status) {
        Task task = getTaskEntity(userId, taskId);
        task.setStatus(status);
        taskMapper.updateById(task);
        clearTaskCache(userId);
        return toVO(task);
    }

    @Override
    public TaskStatisticsResponse getStatistics(Long userId, Long planId) {
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<Task>()
                .eq(Task::getUserId, userId);
        if (planId != null) {
            wrapper.eq(Task::getPlanId, planId);
        }

        List<Task> tasks = taskMapper.selectList(wrapper);

        long total = tasks.size();
        long pending = tasks.stream().filter(t -> TaskStatus.PENDING.name().equals(t.getStatus())).count();
        long inProgress = tasks.stream().filter(t -> TaskStatus.IN_PROGRESS.name().equals(t.getStatus())).count();
        long completed = tasks.stream().filter(t -> TaskStatus.COMPLETED.name().equals(t.getStatus())).count();
        long cancelled = tasks.stream().filter(t -> TaskStatus.CANCELLED.name().equals(t.getStatus())).count();

        return TaskStatisticsResponse.builder()
                .total(total)
                .pending(pending)
                .inProgress(inProgress)
                .completed(completed)
                .cancelled(cancelled)
                .build();
    }

    @Override
    public List<TaskVO> getTodayTasks(Long userId) {
        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<Task>()
                .eq(Task::getUserId, userId)
                .eq(Task::getDueDate, LocalDate.now())
                .ne(Task::getStatus, TaskStatus.CANCELLED.name())
                .orderByAsc(Task::getPriority)
                .orderByAsc(Task::getSortOrder);

        return taskMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TaskVO> getUpcomingTasks(Long userId, int days) {
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(days);

        LambdaQueryWrapper<Task> wrapper = new LambdaQueryWrapper<Task>()
                .eq(Task::getUserId, userId)
                .between(Task::getDueDate, start, end)
                .ne(Task::getStatus, TaskStatus.CANCELLED.name())
                .orderByAsc(Task::getDueDate)
                .orderByAsc(Task::getSortOrder);

        return taskMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void batchInsert(List<Task> tasks) {
        if (tasks != null && !tasks.isEmpty()) {
            taskMapper.insert(tasks);
        }
    }

    private Task getTaskEntity(Long userId, Long taskId) {
        Task task = taskMapper.selectById(taskId);
        if (task == null || !task.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Task", taskId);
        }
        return task;
    }

    private void clearTaskCache(Long userId) {
        redisUtils.deleteByPattern(RedisConstants.TASK_LIST_PREFIX + userId + ":*");
        redisUtils.deleteByPattern(RedisConstants.TASK_COUNT_PREFIX + userId + ":*");
    }

    private TaskVO toVO(Task task) {
        String planTitle = null;
        if (task.getPlanId() != null) {
            Plan plan = planMapper.selectById(task.getPlanId());
            if (plan != null) {
                planTitle = plan.getTitle();
            }
        }

        ReminderVO upcomingReminder = null;
        List<Reminder> reminders = reminderMapper.selectList(
                new LambdaQueryWrapper<Reminder>()
                        .eq(Reminder::getTaskId, task.getId())
                        .eq(Reminder::getStatus, "PENDING")
                        .orderByAsc(Reminder::getRemindAt)
                        .last("LIMIT 1"));
        if (!reminders.isEmpty()) {
            upcomingReminder = ReminderVO.builder()
                    .id(reminders.get(0).getId())
                    .taskId(reminders.get(0).getTaskId())
                    .remindAt(reminders.get(0).getRemindAt())
                    .message(reminders.get(0).getMessage())
                    .status(reminders.get(0).getStatus())
                    .createdAt(reminders.get(0).getCreatedAt())
                    .build();
        }

        List<String> tagList = task.getTags() != null
                ? Arrays.asList(task.getTags().split(","))
                : Collections.emptyList();

        return TaskVO.builder()
                .id(task.getId())
                .planId(task.getPlanId())
                .planTitle(planTitle)
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .estimatedMin(task.getEstimatedMin())
                .dueDate(task.getDueDate())
                .sortOrder(task.getSortOrder())
                .aiGenerated(task.getAiGenerated())
                .tags(tagList)
                .upcomingReminder(upcomingReminder)
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}
