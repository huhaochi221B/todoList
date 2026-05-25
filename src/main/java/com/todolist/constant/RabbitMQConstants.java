package com.todolist.constant;

public class RabbitMQConstants {

    private RabbitMQConstants() {}

    // AI Generation
    public static final String AI_EXCHANGE = "todolist.exchange.ai";
    public static final String AI_QUEUE = "todolist.queue.ai.generate";
    public static final String AI_ROUTING_KEY = "ai.generate";
    public static final String AI_DLX_EXCHANGE = "todolist.exchange.ai.dlx";
    public static final String AI_DLQ_QUEUE = "todolist.queue.ai.generate.dlq";
    public static final String AI_DLQ_ROUTING_KEY = "ai.generate.dlq";

    // Reminder
    public static final String REMINDER_EXCHANGE = "todolist.exchange.reminder";
    public static final String REMINDER_QUEUE = "todolist.queue.reminder.send";
    public static final String REMINDER_ROUTING_KEY = "reminder.send";
    public static final String REMINDER_DLX_EXCHANGE = "todolist.exchange.reminder.dlx";
    public static final String REMINDER_DLQ_QUEUE = "todolist.queue.reminder.send.dlq";
    public static final String REMINDER_DLQ_ROUTING_KEY = "reminder.send.dlq";
}
