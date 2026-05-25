package com.todolist.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.todolist.entity.Plan;
import org.apache.ibatis.annotations.Update;

public interface PlanMapper extends BaseMapper<Plan> {

    @Update("UPDATE plan SET status = #{status}, total_tasks = #{totalTasks} WHERE id = #{id}")
    int updateGenerationResult(Long id, String status, Integer totalTasks);
}
