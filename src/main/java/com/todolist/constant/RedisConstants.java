package com.todolist.constant;

public class RedisConstants {

    private RedisConstants() {}

    // JWT token blacklist: todolist:auth:token:blacklist:{jti}
    public static final String TOKEN_BLACKLIST_PREFIX = "todolist:auth:token:blacklist:";

    // Refresh token: todolist:auth:refresh:{userId}
    public static final String REFRESH_TOKEN_PREFIX = "todolist:auth:refresh:";

    // Rate limiting: todolist:ratelimit:{userId}:{endpoint}
    public static final String RATE_LIMIT_PREFIX = "todolist:ratelimit:";
    public static final String RATE_LIMIT_IP_PREFIX = "todolist:ratelimit:ip:";

    // Task cache: todolist:task:detail:{taskId}
    public static final String TASK_DETAIL_PREFIX = "todolist:task:detail:";
    // Task list cache: todolist:task:list:{userId}:*
    public static final String TASK_LIST_PREFIX = "todolist:task:list:";
    // Task count cache: todolist:task:count:{userId}:status:{status}
    public static final String TASK_COUNT_PREFIX = "todolist:task:count:";

    // Plan cache: todolist:plan:detail:{planId}
    public static final String PLAN_DETAIL_PREFIX = "todolist:plan:detail:";
    // Plan list cache: todolist:plan:list:{userId}
    public static final String PLAN_LIST_PREFIX = "todolist:plan:list:";

    // AI generation status: todolist:ai:generation:{planId}
    public static final String AI_GENERATION_PREFIX = "todolist:ai:generation:";
    // AI dedup: todolist:ai:dedup:{contentHash}
    public static final String AI_DEDUP_PREFIX = "todolist:ai:dedup:";

    // Distributed lock: todolist:lock:reminder:process
    public static final String REMINDER_LOCK_KEY = "todolist:lock:reminder:process";

    // TTLs (seconds)
    public static final long TASK_DETAIL_TTL = 1800L;
    public static final long TASK_LIST_TTL = 300L;
    public static final long TASK_COUNT_TTL = 300L;
    public static final long PLAN_DETAIL_TTL = 1800L;
    public static final long PLAN_LIST_TTL = 600L;
    public static final long AI_GENERATION_TTL = 600L;
    public static final long AI_DEDUP_TTL = 86400L;
    public static final long REMINDER_LOCK_TTL = 30L;
}
