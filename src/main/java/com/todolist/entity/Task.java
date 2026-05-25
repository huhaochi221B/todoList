package com.todolist.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("task")
public class Task {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long planId;
    private Long groupId;
    private String title;
    private String description;
    private String status;
    private String priority;
    private Integer estimatedMin;
    private LocalDate dueDate;
    private Integer sortOrder;
    private Boolean aiGenerated;
    private String tags;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
