package com.todolist.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.todolist.constant.RedisConstants;
import com.todolist.dto.deepseek.DeepSeekRequest;
import com.todolist.dto.deepseek.DeepSeekResponse;
import com.todolist.entity.Plan;
import com.todolist.entity.PlanGroup;
import com.todolist.entity.Task;
import com.todolist.enums.PlanStatus;
import com.todolist.enums.TaskStatus;
import com.todolist.exception.AIServiceException;
import com.todolist.mapper.PlanGroupMapper;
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
    private final PlanGroupMapper planGroupMapper;
    private final TaskService taskService;
    private final RedisUtils redisUtils;

    public AIServiceImpl(RestTemplate deepSeekRestTemplate,
                         ObjectMapper objectMapper,
                         PlanMapper planMapper,
                         PlanGroupMapper planGroupMapper,
                         TaskService taskService,
                         RedisUtils redisUtils) {
        this.deepSeekRestTemplate = deepSeekRestTemplate;
        this.objectMapper = objectMapper;
        this.planMapper = planMapper;
        this.planGroupMapper = planGroupMapper;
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

            // Parse and create groups + tasks
            List<Task> tasks = parseGroupsAndTasks(jsonContent, plan);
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

    private List<Task> parseGroupsAndTasks(String jsonContent, Plan plan) throws JsonProcessingException {
        JsonNode root = objectMapper.readTree(jsonContent);

        // Support both old flat "tasks" and new "groups" format
        JsonNode groupsNode = root.get("groups");
        if (groupsNode != null && groupsNode.isArray()) {
            return parseGroupedTasks(groupsNode, plan);
        }

        // Fallback: flat tasks format (backwards compatible)
        JsonNode tasksNode = root.get("tasks");
        if (tasksNode == null || !tasksNode.isArray()) {
            throw new AIServiceException("AI response does not contain 'groups' or 'tasks' array");
        }
        return parseFlatTasks(tasksNode, plan);
    }

    private List<Task> parseGroupedTasks(JsonNode groupsNode, Plan plan) {
        List<Task> allTasks = new ArrayList<>();
        int groupSortOrder = 0;
        int taskSortOrder = 0;

        for (JsonNode groupNode : groupsNode) {
            PlanGroup group = new PlanGroup();
            group.setPlanId(plan.getId());
            group.setName(groupNode.get("name").asText());
            group.setDescription(groupNode.has("description") ? groupNode.get("description").asText() : null);
            group.setSortOrder(groupSortOrder++);
            planGroupMapper.insert(group);

            JsonNode tasksNode = groupNode.get("tasks");
            if (tasksNode != null && tasksNode.isArray()) {
                for (JsonNode taskNode : tasksNode) {
                    Task task = buildTaskFromNode(taskNode, plan);
                    task.setGroupId(group.getId());
                    task.setSortOrder(taskSortOrder++);
                    allTasks.add(task);
                }
            }
        }

        return allTasks;
    }

    private List<Task> parseFlatTasks(JsonNode tasksNode, Plan plan) {
        List<Task> allTasks = new ArrayList<>();
        int sortOrder = 0;

        for (JsonNode node : tasksNode) {
            Task task = buildTaskFromNode(node, plan);
            task.setSortOrder(sortOrder++);
            allTasks.add(task);
        }

        return allTasks;
    }

    private Task buildTaskFromNode(JsonNode node, Plan plan) {
        Task task = new Task();
        task.setUserId(plan.getUserId());
        task.setPlanId(plan.getId());
        task.setTitle(node.get("title").asText());
        task.setDescription(node.has("description") ? node.get("description").asText() : null);
        task.setPriority(node.get("priority").asText());
        if (node.has("estimatedMinutes")) {
            task.setEstimatedMin(node.get("estimatedMinutes").asInt());
        }
        if (node.has("day")) {
            task.setDueDate(plan.getCreatedAt().toLocalDate()
                    .plusDays(node.get("day").asLong() - 1));
        }
        task.setAiGenerated(true);
        task.setStatus(TaskStatus.PENDING.name());

        if (node.has("tags")) {
            List<String> tagList = new ArrayList<>();
            node.get("tags").forEach(t -> tagList.add(t.asText()));
            task.setTags(String.join(",", tagList));
        }

        return task;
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
                produce a HIERARCHICAL plan structure following this EXACT schema:

                {
                  "planSummary": "A 2-3 sentence summary of the overall learning plan",
                  "estimatedTotalHours": 60,
                  "groups": [
                    {
                      "name": "Phase 1: Preparation and Environment Setup (Day 1-3)",
                      "description": "Set up the development environment and understand fundamental concepts",
                      "tasks": [
                        {
                          "day": 1,
                          "title": "Install JDK and IDE",
                          "description": "Download and install JDK 17, IntelliJ IDEA, and configure environment variables",
                          "priority": "HIGH",
                          "estimatedMinutes": 60,
                          "tags": ["setup", "tools"]
                        }
                      ]
                    }
                  ]
                }

                Rules:
                1. Group tasks into 3-6 logical plan groups (phases/modules) that represent major learning milestones.
                2. Each group must have a clear, descriptive name and a brief description of what the phase covers.
                3. Generate enough tasks to fill each day of the specified duration.
                4. Each day should have tasks totaling approximately the daily available minutes.
                5. Progress from fundamentals to advanced topics across groups.
                6. Include practical exercises/coding tasks, not just reading.
                7. Use priority: URGENT for exam-critical topics, HIGH for core fundamentals, MEDIUM for supplementary knowledge, LOW for nice-to-haves.
                8. Tags should be 1-3 words each, lowerCamelCase.
                9. Return ONLY valid JSON. Do not include markdown code fences or any explanatory text.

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
