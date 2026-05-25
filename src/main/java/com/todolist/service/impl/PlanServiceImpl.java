package com.todolist.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.todolist.constant.RedisConstants;
import com.todolist.dto.request.PlanCreateRequest;
import com.todolist.dto.request.PlanUpdateRequest;
import com.todolist.dto.response.PlanGroupVO;
import com.todolist.dto.response.PlanVO;
import com.todolist.dto.response.TaskVO;
import com.todolist.entity.Plan;
import com.todolist.entity.PlanGroup;
import com.todolist.entity.Task;
import com.todolist.enums.PlanStatus;
import com.todolist.enums.TaskStatus;
import com.todolist.exception.BusinessException;
import com.todolist.exception.ResourceNotFoundException;
import com.todolist.mapper.PlanGroupMapper;
import com.todolist.mapper.PlanMapper;
import com.todolist.mapper.TaskMapper;
import com.todolist.service.PlanService;
import com.todolist.utils.RedisUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class PlanServiceImpl implements PlanService {

    private final PlanMapper planMapper;
    private final PlanGroupMapper planGroupMapper;
    private final TaskMapper taskMapper;
    private final RedisUtils redisUtils;

    public PlanServiceImpl(PlanMapper planMapper, PlanGroupMapper planGroupMapper,
                           TaskMapper taskMapper, RedisUtils redisUtils) {
        this.planMapper = planMapper;
        this.planGroupMapper = planGroupMapper;
        this.taskMapper = taskMapper;
        this.redisUtils = redisUtils;
    }

    @Override
    @Transactional
    public PlanVO createPlan(Long userId, PlanCreateRequest request) {
        Plan plan = new Plan();
        plan.setUserId(userId);
        plan.setTitle(request.getTitle());
        plan.setRawInput(request.getRawInput() != null ? request.getRawInput() : "");
        plan.setDurationDays(request.getDurationDays());
        plan.setStatus(PlanStatus.DRAFT.name());
        plan.setTotalTasks(0);
        planMapper.insert(plan);

        clearPlanCache(userId);
        return toVO(plan, false);
    }

    @Override
    @Transactional
    public PlanVO updatePlan(Long userId, Long planId, PlanUpdateRequest request) {
        Plan plan = getPlanEntity(userId, planId);

        if (request.getTitle() != null) {
            plan.setTitle(request.getTitle());
        }
        if (request.getDurationDays() != null) {
            plan.setDurationDays(request.getDurationDays());
        }
        planMapper.updateById(plan);

        clearPlanCache(userId);
        return toVO(plan, false);
    }

    @Override
    @Transactional
    public void deletePlan(Long userId, Long planId, boolean deleteTasks) {
        Plan plan = getPlanEntity(userId, planId);

        // Delete plan groups first
        planGroupMapper.delete(new LambdaQueryWrapper<PlanGroup>().eq(PlanGroup::getPlanId, planId));

        if (deleteTasks) {
            taskMapper.delete(new LambdaQueryWrapper<Task>().eq(Task::getPlanId, planId));
        } else {
            // Set plan_id and group_id to null for tasks under this plan
            List<Task> tasks = taskMapper.selectList(
                    new LambdaQueryWrapper<Task>().eq(Task::getPlanId, planId));
            for (Task task : tasks) {
                task.setPlanId(null);
                task.setGroupId(null);
                taskMapper.updateById(task);
            }
        }

        planMapper.deleteById(planId);
        clearPlanCache(userId);
    }

    @Override
    public PlanVO getPlan(Long userId, Long planId) {
        // Check cache
        String cacheKey = RedisConstants.PLAN_DETAIL_PREFIX + planId;
        Object cached = redisUtils.get(cacheKey);
        if (cached instanceof PlanVO) {
            return (PlanVO) cached;
        }

        Plan plan = getPlanEntity(userId, planId);
        PlanVO vo = toVO(plan, true);
        redisUtils.set(cacheKey, vo, RedisConstants.PLAN_DETAIL_TTL, TimeUnit.SECONDS);
        return vo;
    }

    @Override
    public IPage<PlanVO> listPlans(Long userId, int page, int size) {
        Page<Plan> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Plan> wrapper = new LambdaQueryWrapper<Plan>()
                .eq(Plan::getUserId, userId)
                .orderByDesc(Plan::getCreatedAt);

        IPage<Plan> planPage = planMapper.selectPage(pageParam, wrapper);
        return planPage.convert(p -> toVO(p, false));
    }

    @Override
    public List<PlanVO> getPlanTasks(Long userId, Long planId) {
        Plan plan = getPlanEntity(userId, planId);

        List<Task> tasks = taskMapper.selectList(
                new LambdaQueryWrapper<Task>()
                        .eq(Task::getPlanId, planId)
                        .orderByAsc(Task::getSortOrder));

        // Return tasks as a list under a single plan view
        // For now, return tasks converted to TaskVO
        PlanVO planVO = toVO(plan, false);
        planVO.setTasks(tasks.stream().map(this::taskToVO).collect(Collectors.toList()));

        return List.of(planVO);
    }

    private Plan getPlanEntity(Long userId, Long planId) {
        Plan plan = planMapper.selectById(planId);
        if (plan == null || !plan.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Plan", planId);
        }
        return plan;
    }

    private void clearPlanCache(Long userId) {
        redisUtils.deleteByPattern(RedisConstants.PLAN_LIST_PREFIX + userId + "*");
        redisUtils.deleteByPattern(RedisConstants.PLAN_DETAIL_PREFIX + "*");
    }

    private PlanVO toVO(Plan plan, boolean includeTasks) {
        // Count completed tasks
        long completedCount = 0;
        if (plan.getId() != null) {
            completedCount = taskMapper.selectCount(
                    new LambdaQueryWrapper<Task>()
                            .eq(Task::getPlanId, plan.getId())
                            .eq(Task::getStatus, TaskStatus.COMPLETED.name()));
        }

        double completionPercent = plan.getTotalTasks() > 0
                ? (double) completedCount / plan.getTotalTasks() * 100
                : 0.0;

        List<PlanGroupVO> groups = Collections.emptyList();
        if (includeTasks) {
            // Fetch groups for this plan
            List<PlanGroup> planGroups = planGroupMapper.selectList(
                    new LambdaQueryWrapper<PlanGroup>()
                            .eq(PlanGroup::getPlanId, plan.getId())
                            .orderByAsc(PlanGroup::getSortOrder));

            // Fetch all tasks for this plan, grouped by group_id
            List<Task> allTasks = taskMapper.selectList(
                    new LambdaQueryWrapper<Task>()
                            .eq(Task::getPlanId, plan.getId())
                            .orderByAsc(Task::getSortOrder));

            groups = planGroups.stream()
                    .map(g -> {
                        List<TaskVO> groupTasks = allTasks.stream()
                                .filter(t -> g.getId().equals(t.getGroupId()))
                                .map(this::taskToVO)
                                .collect(Collectors.toList());
                        return PlanGroupVO.builder()
                                .id(g.getId())
                                .name(g.getName())
                                .description(g.getDescription())
                                .sortOrder(g.getSortOrder())
                                .tasks(groupTasks)
                                .build();
                    })
                    .collect(Collectors.toList());

            // Ungrouped tasks (those without group_id, for backwards compatibility)
            List<TaskVO> ungroupedTasks = allTasks.stream()
                    .filter(t -> t.getGroupId() == null)
                    .map(this::taskToVO)
                    .collect(Collectors.toList());
            if (!ungroupedTasks.isEmpty()) {
                groups.add(PlanGroupVO.builder()
                        .name("Tasks")
                        .tasks(ungroupedTasks)
                        .sortOrder(Integer.MAX_VALUE)
                        .build());
            }
        }

        return PlanVO.builder()
                .id(plan.getId())
                .title(plan.getTitle())
                .rawInput(plan.getRawInput())
                .status(plan.getStatus())
                .totalTasks(plan.getTotalTasks())
                .completedTasks((int) completedCount)
                .durationDays(plan.getDurationDays())
                .completionPercent(Math.round(completionPercent * 10.0) / 10.0)
                .groups(groups)
                .createdAt(plan.getCreatedAt())
                .updatedAt(plan.getUpdatedAt())
                .build();
    }

    private TaskVO taskToVO(Task task) {
        List<String> tagList = task.getTags() != null
                ? Arrays.asList(task.getTags().split(","))
                : Collections.emptyList();

        return TaskVO.builder()
                .id(task.getId())
                .planId(task.getPlanId())
                .groupId(task.getGroupId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .estimatedMin(task.getEstimatedMin())
                .dueDate(task.getDueDate())
                .sortOrder(task.getSortOrder())
                .aiGenerated(task.getAiGenerated())
                .tags(tagList)
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}
