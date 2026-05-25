package com.todolist.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.todolist.constant.RedisConstants;
import com.todolist.dto.deepseek.DeepSeekRequest;
import com.todolist.dto.deepseek.DeepSeekResponse;
import com.todolist.entity.Plan;
import com.todolist.entity.Task;
import com.todolist.enums.PlanStatus;
import com.todolist.enums.TaskStatus;
import com.todolist.exception.AIServiceException;
import com.todolist.mapper.PlanMapper;
import com.todolist.service.AIService;
import com.todolist.service.TaskService;
import com.todolist.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class AIServiceImpl implements AIService {

    @Value("${deepseek.api.key}")
    private String apiKey;

    @Value("${deepseek.api.url}")
    private String apiUrl;

    @Value("${deepseek.api.model}")
    private String model;

    private final RestTemplate deepSeekRestTemplate;
    private final ObjectMapper objectMapper;
    private final PlanMapper planMapper;
    private final TaskService taskService;
    private final RedisUtils redisUtils;

    public AIServiceImpl(RestTemplate deepSeekRestTemplate,
                         ObjectMapper objectMapper,
                         PlanMapper planMapper,
                         TaskService taskService,
                         RedisUtils redisUtils) {
        this.deepSeekRestTemplate = deepSeekRestTemplate;
        this.objectMapper = objectMapper;
        this.planMapper = planMapper;
        this.taskService = taskService;
        this.redisUtils = redisUtils;
    }

    @Override
    public void generatePlanTasks(Long planId, Long userId, String rawInput, String prompt) {
        log.info("Starting AI generation for plan {}", planId);

        // Build DeepSeek request
        String systemPrompt = buildSystemPrompt();
        String userPrompt = prompt != null ? prompt : buildUserPrompt(rawInput, 30, 120, "BEGINNER", null);

        DeepSeekRequest request = DeepSeekRequest.builder()
                .model(model)
                .temperature(0.7)
                .maxTokens(4000)
                .responseFormat(Map.of("type", "json_object"))
                .messages(List.of(
                        DeepSeekRequest.Message.of("system", systemPrompt),
                        DeepSeekRequest.Message.of("user", userPrompt)
                ))
                .build();

        try {
            // Call DeepSeek API
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<DeepSeekRequest> entity = new HttpEntity<>(request, headers);
            ResponseEntity<DeepSeekResponse> responseEntity = deepSeekRestTemplate.postForEntity(
                    apiUrl, entity, DeepSeekResponse.class);

            DeepSeekResponse response = responseEntity.getBody();
            if (response == null || response.getChoices() == null || response.getChoices().isEmpty()) {
                throw new AIServiceException("Empty response from DeepSeek API");
            }

            String jsonContent = response.getChoices().get(0).getMessage().getContent();
            log.info("DeepSeek response received, length={}", jsonContent.length());

            // Save raw response
            Plan plan = planMapper.selectById(planId);
            plan.setAiResponse(jsonContent);
            planMapper.updateById(plan);

            // Parse and create tasks
            List<Task> tasks = parseTasksFromAIResponse(jsonContent, plan);
            taskService.batchInsert(tasks);

            // Update plan status
            plan.setStatus(PlanStatus.COMPLETED.name());
            plan.setTotalTasks(tasks.size());
            planMapper.updateById(plan);

            // Update Redis generation status
            String statusKey = RedisConstants.AI_GENERATION_PREFIX + planId;
            redisUtils.set(statusKey, "COMPLETED", RedisConstants.AI_GENERATION_TTL,
                    java.util.concurrent.TimeUnit.SECONDS);

            // Clear caches
            clearPlanCache(userId);

            log.info("AI generation completed for plan {}, generated {} tasks", planId, tasks.size());

        } catch (RestClientException e) {
            log.error("DeepSeek API call failed for plan {}", planId, e);
            markPlanFailed(planId);
            throw new AIServiceException("DeepSeek API call failed: " + e.getMessage(), e);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse DeepSeek response for plan {}", planId, e);
            markPlanFailed(planId);
            throw new AIServiceException("Failed to parse AI response: " + e.getMessage(), e);
        }
    }

    private List<Task> parseTasksFromAIResponse(String jsonContent, Plan plan) throws JsonProcessingException {
        JsonNode root = objectMapper.readTree(jsonContent);
        JsonNode tasksNode = root.get("tasks");

        if (tasksNode == null || !tasksNode.isArray()) {
            throw new AIServiceException("AI response does not contain 'tasks' array");
        }

        List<Task> tasks = new ArrayList<>();
        int sortOrder = 0;

        for (JsonNode node : tasksNode) {
            Task task = new Task();
            task.setUserId(plan.getUserId());
            task.setPlanId(plan.getId());
            task.setTitle(node.get("title").asText());
            task.setDescription(node.has("description") ? node.get("description").asText() : null);
            task.setPriority(node.get("priority").asText());
            task.setEstimatedMin(node.get("estimatedMinutes").asInt());
            task.setDueDate(plan.getCreatedAt().toLocalDate()
                    .plusDays(node.get("day").asLong() - 1));
            task.setSortOrder(sortOrder++);
            task.setAiGenerated(true);
            task.setStatus(TaskStatus.PENDING.name());

            if (node.has("tags")) {
                List<String> tagList = new ArrayList<>();
                node.get("tags").forEach(t -> tagList.add(t.asText()));
                task.setTags(String.join(",", tagList));
            }

            tasks.add(task);
        }

        return tasks;
    }

    private void markPlanFailed(Long planId) {
        Plan plan = planMapper.selectById(planId);
        if (plan != null) {
            plan.setStatus(PlanStatus.FAILED.name());
            planMapper.updateById(plan);
        }
        String statusKey = RedisConstants.AI_GENERATION_PREFIX + planId;
        redisUtils.set(statusKey, "FAILED", RedisConstants.AI_GENERATION_TTL,
                java.util.concurrent.TimeUnit.SECONDS);
    }

    private void clearPlanCache(Long userId) {
        redisUtils.deleteByPattern(RedisConstants.PLAN_LIST_PREFIX + userId + "*");
        redisUtils.deleteByPattern(RedisConstants.PLAN_DETAIL_PREFIX + "*");
    }

    private String buildSystemPrompt() {
        return """
                You are an expert study plan designer. You create structured, practical learning task lists.

                Given a student's rough study goal, duration, daily available time, difficulty level, and focus areas,
                produce a JSON array of learning tasks following this EXACT schema:

                {
                  "planSummary": "A 2-3 sentence summary of the overall learning plan",
                  "estimatedTotalHours": 60,
                  "tasks": [
                    {
                      "day": 1,
                      "title": "Setting up the Development Environment",
                      "description": "Install JDK 17, IntelliJ IDEA, Maven, and create a 'Hello World' Spring Boot project. Verify everything runs correctly.",
                      "priority": "HIGH",
                      "estimatedMinutes": 60,
                      "tags": ["setup", "tools"],
                      "category": "PREPARATION"
                    }
                  ]
                }

                Rules:
                1. Generate enough tasks to fill each day of the specified duration.
                2. Each day should have tasks totaling approximately the daily available minutes.
                3. Progress from fundamentals to advanced topics.
                4. Include practical exercises/coding tasks, not just reading.
                5. Use priority: URGENT for exam-critical topics, HIGH for core fundamentals, MEDIUM for supplementary knowledge, LOW for nice-to-haves.
                6. Use categories: PREPARATION, THEORY, PRACTICE, PROJECT, REVIEW, ASSESSMENT.
                7. Tags should be 1-3 words each, lowerCamelCase.
                8. Return ONLY valid JSON. Do not include markdown code fences or any explanatory text.

                Difficulty levels:
                - BEGINNER: Start with fundamentals, heavy on environment setup and basic concepts.
                - INTERMEDIATE: Assume basic knowledge, focus on patterns and real-world usage.
                - ADVANCED: Deep dives into internals, performance, and architecture decisions.
                """;
    }

    private String buildUserPrompt(String rawInput, int durationDays, int dailyMinutes,
                                   String difficulty, List<String> focusAreas) {
        StringBuilder sb = new StringBuilder();
        sb.append("Create a ").append(durationDays).append("-day learning plan with the following details:\n\n");
        sb.append("Goal: ").append(rawInput).append("\n");
        sb.append("Duration: ").append(durationDays).append(" days\n");
        sb.append("Daily study time: ").append(dailyMinutes).append(" minutes per day\n");
        sb.append("Difficulty level: ").append(difficulty != null ? difficulty : "BEGINNER").append("\n");
        if (focusAreas != null && !focusAreas.isEmpty()) {
            sb.append("Focus areas: ").append(String.join(", ", focusAreas)).append("\n");
        }
        return sb.toString();
    }

    public String buildPromptFromRequest(String rawInput, int durationDays, Integer dailyMinutes,
                                         String difficulty, List<String> focusAreas) {
        return buildUserPrompt(rawInput, durationDays,
                dailyMinutes != null ? dailyMinutes : 120,
                difficulty != null ? difficulty : "BEGINNER",
                focusAreas);
    }
}
