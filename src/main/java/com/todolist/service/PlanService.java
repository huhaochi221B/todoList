package com.todolist.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.todolist.dto.request.PlanCreateRequest;
import com.todolist.dto.request.PlanUpdateRequest;
import com.todolist.dto.response.PlanVO;

import java.util.List;

public interface PlanService {

    PlanVO createPlan(Long userId, PlanCreateRequest request);

    PlanVO updatePlan(Long userId, Long planId, PlanUpdateRequest request);

    void deletePlan(Long userId, Long planId, boolean deleteTasks);

    PlanVO getPlan(Long userId, Long planId);

    IPage<PlanVO> listPlans(Long userId, int page, int size);

    List<PlanVO> getPlanTasks(Long userId, Long planId);
}
