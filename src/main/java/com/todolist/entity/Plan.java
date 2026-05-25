package com.todolist.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("plan")
public class Plan {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String rawInput;
    private String aiPrompt;
    private String aiResponse;
    private String status;
    private Integer totalTasks;
    private Integer durationDays;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
