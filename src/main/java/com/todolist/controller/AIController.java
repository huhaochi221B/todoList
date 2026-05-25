package com.todolist.controller;

import com.todolist.constant.RabbitMQConstants;
import com.todolist.constant.RedisConstants;
import com.todolist.dto.message.AIGenerateMessage;
import com.todolist.dto.request.AIGenerateRequest;
import com.todolist.dto.request.AIRegenerateRequest;
import com.todolist.dto.request.AISuggestTasksRequest;
import com.todolist.dto.response.AIGenerationStatusResponse;
import com.todolist.dto.response.ApiResponse;
import com.todolist.entity.Plan;
import com.todolist.enums.PlanStatus;
import com.todolist.exception.BusinessException;
import com.todolist.mapper.PlanMapper;
import com.todolist.service.impl.AIServiceImpl;
import com.todolist.utils.RedisUtils;
import jakarta.validation.Valid;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final PlanMapper planMapper;
    private final AIServiceImpl aiService;
    private final RabbitTemplate rabbitTemplate;
    private final RedisUtils redisUtils;

    public AIController(PlanMapper planMapper,
                        AIServiceImpl aiService,
                        RabbitTemplate rabbitTemplate,
                        RedisUtils redisUtils) {
        this.planMapper = planMapper;
        this.aiService = aiService;
        this.rabbitTemplate = rabbitTemplate;
        this.redisUtils = redisUtils;
    }

    @PostMapping("/generate-plan")
    public ApiResponse<AIGenerationStatusResponse> generatePlan(
            @Valid @RequestBody AIGenerateRequest request) {
        Long userId = getCurrentUserId();

        // Create plan draft
        Plan plan = new Plan();
        plan.setUserId(userId);
        plan.setTitle("AI Generated Plan");
        plan.setRawInput(request.getRawInput());
        plan.setDurationDays(request.getDurationDays());
        plan.setStatus(PlanStatus.GENERATING.name());
        plan.setTotalTasks(0);
        planMapper.insert(plan);

        // Build prompt
        String prompt = aiService.buildPromptFromRequest(
                request.getRawInput(),
                request.getDurationDays(),
                request.getDailyMinutes(),
                request.getDifficulty(),
                request.getFocusAreas());

        // Set generation status in Redis
        String statusKey = RedisConstants.AI_GENERATION_PREFIX + plan.getId();
        redisUtils.set(statusKey, "GENERATING", RedisConstants.AI_GENERATION_TTL,
                java.util.concurrent.TimeUnit.SECONDS);

        // Publish message to RabbitMQ
        AIGenerateMessage msg = AIGenerateMessage.builder()
                .planId(plan.getId())
                .userId(userId)
                .rawInput(request.getRawInput())
                .prompt(prompt)
                .retryCount(0)
                .build();

        rabbitTemplate.convertAndSend(
                RabbitMQConstants.AI_EXCHANGE,
                RabbitMQConstants.AI_ROUTING_KEY,
                msg);

        AIGenerationStatusResponse response = AIGenerationStatusResponse.builder()
                .planId(plan.getId())
                .status(PlanStatus.GENERATING.name())
                .build();

        return ApiResponse.success(response);
    }

    @GetMapping("/generation-status/{planId}")
    public ApiResponse<AIGenerationStatusResponse> getGenerationStatus(@PathVariable Long planId) {
        String statusKey = RedisConstants.AI_GENERATION_PREFIX + planId;
        String status = (String) redisUtils.get(statusKey);

        if (status == null) {
            // Check DB
            Plan plan = planMapper.selectById(planId);
            if (plan == null) {
                throw new BusinessException(3003, "Plan not found");
            }
            status = plan.getStatus();
        }

        AIGenerationStatusResponse response = AIGenerationStatusResponse.builder()
                .planId(planId)
                .status(status)
                .build();

        if (PlanStatus.COMPLETED.name().equals(status)) {
            Plan plan = planMapper.selectById(planId);
            if (plan != null) {
                response.setTotalTasks(plan.getTotalTasks());
            }
        }

        return ApiResponse.success(response);
    }

    @PostMapping("/regenerate-plan")
    public ApiResponse<AIGenerationStatusResponse> regeneratePlan(
            @Valid @RequestBody AIRegenerateRequest request) {
        Long userId = getCurrentUserId();

        Plan plan = planMapper.selectById(request.getPlanId());
        if (plan == null || !plan.getUserId().equals(userId)) {
            throw new BusinessException(3003, "Plan not found");
        }

        plan.setRawInput(request.getRawInput());
        plan.setStatus(PlanStatus.GENERATING.name());
        if (request.getDurationDays() != null) {
            plan.setDurationDays(request.getDurationDays());
        }
        planMapper.updateById(plan);

        // Build prompt
        int durationDays = request.getDurationDays() != null
                ? request.getDurationDays() : (plan.getDurationDays() != null ? plan.getDurationDays() : 30);

        String prompt = aiService.buildPromptFromRequest(
                request.getRawInput(), durationDays, null, null, null);

        // Update Redis status
        String statusKey = RedisConstants.AI_GENERATION_PREFIX + plan.getId();
        redisUtils.set(statusKey, "GENERATING", RedisConstants.AI_GENERATION_TTL,
                java.util.concurrent.TimeUnit.SECONDS);

        // Publish message
        AIGenerateMessage msg = AIGenerateMessage.builder()
                .planId(plan.getId())
                .userId(userId)
                .rawInput(request.getRawInput())
                .prompt(prompt)
                .retryCount(0)
                .build();

        rabbitTemplate.convertAndSend(
                RabbitMQConstants.AI_EXCHANGE,
                RabbitMQConstants.AI_ROUTING_KEY,
                msg);

        AIGenerationStatusResponse response = AIGenerationStatusResponse.builder()
                .planId(plan.getId())
                .status(PlanStatus.GENERATING.name())
                .build();

        return ApiResponse.success(response);
    }

    @PostMapping("/suggest-tasks")
    public ApiResponse<AIGenerationStatusResponse> suggestTasks(
            @Valid @RequestBody AISuggestTasksRequest request) {
        Long userId = getCurrentUserId();

        Plan plan = planMapper.selectById(request.getPlanId());
        if (plan == null || !plan.getUserId().equals(userId)) {
            throw new BusinessException(3003, "Plan not found");
        }

        // Build a prompt for adding additional tasks
        String prompt = "Add additional tasks to the existing study plan: " + request.getPrompt() +
                ". Return the tasks in the standard JSON format with 'tasks' array. " +
                "The existing plan covers: " + plan.getRawInput();

        // Update Redis status
        String statusKey = RedisConstants.AI_GENERATION_PREFIX + plan.getId();
        redisUtils.set(statusKey, "GENERATING", RedisConstants.AI_GENERATION_TTL,
                java.util.concurrent.TimeUnit.SECONDS);

        // Set plan to generating
        plan.setStatus(PlanStatus.GENERATING.name());
        planMapper.updateById(plan);

        // Publish message
        AIGenerateMessage msg = AIGenerateMessage.builder()
                .planId(plan.getId())
                .userId(userId)
                .rawInput(plan.getRawInput())
                .prompt(prompt)
                .retryCount(0)
                .build();

        rabbitTemplate.convertAndSend(
                RabbitMQConstants.AI_EXCHANGE,
                RabbitMQConstants.AI_ROUTING_KEY,
                msg);

        AIGenerationStatusResponse response = AIGenerationStatusResponse.builder()
                .planId(plan.getId())
                .status(PlanStatus.GENERATING.name())
                .build();

        return ApiResponse.success(response);
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Long) auth.getDetails();
    }
}
