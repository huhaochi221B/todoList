-- ToDoList Database Schema
-- MySQL 8.0+

CREATE DATABASE IF NOT EXISTS todolist
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE todolist;

-- User table
CREATE TABLE IF NOT EXISTS `user` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT  COMMENT 'Primary key',
    `username`      VARCHAR(50)  NOT NULL                  COMMENT 'Username, unique',
    `email`         VARCHAR(100) NOT NULL                  COMMENT 'Email, unique',
    `password_hash` VARCHAR(255) NOT NULL                  COMMENT 'BCrypt hashed password',
    `nickname`      VARCHAR(100) DEFAULT NULL              COMMENT 'Display name',
    `avatar_url`    VARCHAR(500) DEFAULT NULL              COMMENT 'Avatar image URL',
    `role`          VARCHAR(20)  NOT NULL DEFAULT 'ROLE_USER' COMMENT 'ROLE_USER or ROLE_ADMIN',
    `is_enabled`    TINYINT(1)   NOT NULL DEFAULT 1        COMMENT '0=disabled, 1=enabled',
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='User table';

-- Study plan table
CREATE TABLE IF NOT EXISTS `plan` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT  COMMENT 'Primary key',
    `user_id`       BIGINT       NOT NULL                  COMMENT 'FK to user.id',
    `title`         VARCHAR(200) NOT NULL                  COMMENT 'Plan title',
    `raw_input`     TEXT         NOT NULL                  COMMENT 'Original user input text',
    `ai_prompt`     TEXT         DEFAULT NULL              COMMENT 'The final prompt sent to DeepSeek',
    `ai_response`   MEDIUMTEXT   DEFAULT NULL              COMMENT 'Raw DeepSeek response JSON',
    `status`        VARCHAR(20)  NOT NULL DEFAULT 'DRAFT'  COMMENT 'DRAFT | GENERATING | COMPLETED | FAILED',
    `total_tasks`   INT          NOT NULL DEFAULT 0        COMMENT 'Number of tasks generated',
    `duration_days` INT          DEFAULT NULL              COMMENT 'Planned duration in days',
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_user_created` (`user_id`, `created_at`),
    CONSTRAINT `fk_plan_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Study plan table';

-- Plan group table (hierarchical plan structure)
CREATE TABLE IF NOT EXISTS `plan_group` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT  COMMENT 'Primary key',
    `plan_id`     BIGINT       NOT NULL                  COMMENT 'FK to plan.id',
    `name`        VARCHAR(200) NOT NULL                  COMMENT 'Group name, e.g. Phase 1: Fundamentals',
    `description` TEXT         DEFAULT NULL              COMMENT 'Group description',
    `sort_order`  INT          NOT NULL DEFAULT 0        COMMENT 'Sort order within plan',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_plan_id` (`plan_id`),
    CONSTRAINT `fk_group_plan` FOREIGN KEY (`plan_id`) REFERENCES `plan`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Plan group table';

-- Learning task table
CREATE TABLE IF NOT EXISTS `task` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT  COMMENT 'Primary key',
    `user_id`       BIGINT       NOT NULL                  COMMENT 'FK to user.id',
    `plan_id`       BIGINT       DEFAULT NULL              COMMENT 'FK to plan.id, nullable for manually-created tasks',
    `group_id`      BIGINT       DEFAULT NULL              COMMENT 'FK to plan_group.id, nullable',
    `title`         VARCHAR(200) NOT NULL                  COMMENT 'Task title',
    `description`   TEXT         DEFAULT NULL              COMMENT 'Detailed description',
    `status`        VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING | IN_PROGRESS | COMPLETED | CANCELLED',
    `priority`      VARCHAR(10)  NOT NULL DEFAULT 'MEDIUM' COMMENT 'LOW | MEDIUM | HIGH | URGENT',
    `estimated_min` INT          DEFAULT NULL              COMMENT 'Estimated completion time in minutes',
    `due_date`      DATE         DEFAULT NULL              COMMENT 'Due date',
    `sort_order`    INT          NOT NULL DEFAULT 0        COMMENT 'Sort order within a plan or user list',
    `ai_generated`  TINYINT(1)   NOT NULL DEFAULT 0        COMMENT '0=manual, 1=AI generated',
    `tags`          VARCHAR(500) DEFAULT NULL              COMMENT 'Comma-separated tags',
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_plan_id` (`plan_id`),
    KEY `idx_user_status` (`user_id`, `status`),
    KEY `idx_user_due_date` (`user_id`, `due_date`),
    KEY `idx_user_priority` (`user_id`, `priority`),
    KEY `idx_group_id` (`group_id`),
    CONSTRAINT `fk_task_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_task_plan` FOREIGN KEY (`plan_id`) REFERENCES `plan`(`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_task_group` FOREIGN KEY (`group_id`) REFERENCES `plan_group`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Learning task table';

-- Task reminder table
CREATE TABLE IF NOT EXISTS `reminder` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT  COMMENT 'Primary key',
    `user_id`         BIGINT       NOT NULL                  COMMENT 'FK to user.id',
    `task_id`         BIGINT       NOT NULL                  COMMENT 'FK to task.id',
    `remind_at`       DATETIME     NOT NULL                  COMMENT 'When to send the reminder',
    `message`         VARCHAR(500) NOT NULL                  COMMENT 'Reminder message content',
    `status`          VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING | SENT | CANCELLED | FAILED',
    `delivery_method` VARCHAR(20)  NOT NULL DEFAULT 'PUSH'   COMMENT 'PUSH | SMS | EMAIL',
    `sent_at`         DATETIME     DEFAULT NULL              COMMENT 'Time when actually sent',
    `retry_count`     INT          NOT NULL DEFAULT 0        COMMENT 'Number of retry attempts',
    `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_task_id` (`task_id`),
    KEY `idx_status_remind_at` (`status`, `remind_at`),
    KEY `idx_user_status` (`user_id`, `status`),
    CONSTRAINT `fk_reminder_user` FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_reminder_task` FOREIGN KEY (`task_id`) REFERENCES `task`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Task reminder table';
