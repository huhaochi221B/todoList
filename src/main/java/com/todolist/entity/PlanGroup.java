package com.todolist.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("plan_group")
public class PlanGroup {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long planId;
    private String name;
    private String description;
    private Integer sortOrder;
    private LocalDateTime createdAt;
}
