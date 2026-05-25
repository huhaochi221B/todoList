package com.todolist.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.todolist.dto.request.PlanCreateRequest;
import com.todolist.dto.request.PlanUpdateRequest;
import com.todolist.dto.response.ApiResponse;
import com.todolist.dto.response.PlanVO;
import com.todolist.service.PlanService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/plans")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @PostMapping
    public ApiResponse<PlanVO> createPlan(@Valid @RequestBody PlanCreateRequest request) {
        Long userId = getCurrentUserId();
        return ApiResponse.success(planService.createPlan(userId, request));
    }

    @GetMapping
    public ApiResponse<IPage<PlanVO>> listPlans(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = getCurrentUserId();
        return ApiResponse.success(planService.listPlans(userId, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<PlanVO> getPlan(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        return ApiResponse.success(planService.getPlan(userId, id));
    }

    @PutMapping("/{id}")
    public ApiResponse<PlanVO> updatePlan(@PathVariable Long id,
                                          @Valid @RequestBody PlanUpdateRequest request) {
        Long userId = getCurrentUserId();
        return ApiResponse.success(planService.updatePlan(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> deletePlan(@PathVariable Long id,
                                     @RequestParam(defaultValue = "false") boolean deleteTasks) {
        Long userId = getCurrentUserId();
        planService.deletePlan(userId, id, deleteTasks);
        return ApiResponse.success("Plan deleted", null);
    }

    @GetMapping("/{id}/tasks")
    public ApiResponse<List<PlanVO>> getPlanTasks(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        return ApiResponse.success(planService.getPlanTasks(userId, id));
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Long) auth.getDetails();
    }
}
