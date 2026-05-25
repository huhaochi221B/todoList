package com.todolist.config;

import com.todolist.constant.RabbitMQConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.CustomExchange;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitMQConfig {

    // ==================== AI Generation ====================

    @Bean
    public DirectExchange aiExchange() {
        return new DirectExchange(RabbitMQConstants.AI_EXCHANGE, true, false);
    }

    @Bean
    public Queue aiGenerateQueue() {
        return QueueBuilder.durable(RabbitMQConstants.AI_QUEUE)
                .deadLetterExchange(RabbitMQConstants.AI_DLX_EXCHANGE)
                .deadLetterRoutingKey(RabbitMQConstants.AI_DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public Binding bindingAiGenerate(Queue aiGenerateQueue, DirectExchange aiExchange) {
        return BindingBuilder.bind(aiGenerateQueue).to(aiExchange).with(RabbitMQConstants.AI_ROUTING_KEY);
    }

    // AI DLX
    @Bean
    public DirectExchange aiDlxExchange() {
        return new DirectExchange(RabbitMQConstants.AI_DLX_EXCHANGE, true, false);
    }

    @Bean
    public Queue aiGenerateDlqQueue() {
        return QueueBuilder.durable(RabbitMQConstants.AI_DLQ_QUEUE).build();
    }

    @Bean
    public Binding bindingAiGenerateDlq(Queue aiGenerateDlqQueue, DirectExchange aiDlxExchange) {
        return BindingBuilder.bind(aiGenerateDlqQueue).to(aiDlxExchange)
                .with(RabbitMQConstants.AI_DLQ_ROUTING_KEY);
    }

    // ==================== Reminder (Delayed Message) ====================

    @Bean
    public CustomExchange reminderDelayedExchange() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-delayed-type", "direct");
        return new CustomExchange(RabbitMQConstants.REMINDER_EXCHANGE,
                "x-delayed-message", true, false, args);
    }

    @Bean
    public Queue reminderSendQueue() {
        return QueueBuilder.durable(RabbitMQConstants.REMINDER_QUEUE)
                .deadLetterExchange(RabbitMQConstants.REMINDER_DLX_EXCHANGE)
                .deadLetterRoutingKey(RabbitMQConstants.REMINDER_DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public Binding bindingReminderSend(Queue reminderSendQueue, CustomExchange reminderDelayedExchange) {
        return BindingBuilder.bind(reminderSendQueue).to(reminderDelayedExchange)
                .with(RabbitMQConstants.REMINDER_ROUTING_KEY).noargs();
    }

    // Reminder DLX
    @Bean
    public DirectExchange reminderDlxExchange() {
        return new DirectExchange(RabbitMQConstants.REMINDER_DLX_EXCHANGE, true, false);
    }

    @Bean
    public Queue reminderSendDlqQueue() {
        return QueueBuilder.durable(RabbitMQConstants.REMINDER_DLQ_QUEUE).build();
    }

    @Bean
    public Binding bindingReminderSendDlq(Queue reminderSendDlqQueue, DirectExchange reminderDlxExchange) {
        return BindingBuilder.bind(reminderSendDlqQueue).to(reminderDlxExchange)
                .with(RabbitMQConstants.REMINDER_DLQ_ROUTING_KEY);
    }

    // ==================== Message Converter ====================

    @Bean
    public MessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jackson2JsonMessageConverter());
        return template;
    }
}
