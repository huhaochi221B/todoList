package com.todolist.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.todolist.dto.message.AIGenerateMessage;
import com.todolist.constant.RabbitMQConstants;
import com.todolist.service.AIService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Slf4j
public class AIGenerationConsumer {

    private final AIService aiService;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public AIGenerationConsumer(AIService aiService,
                                RabbitTemplate rabbitTemplate,
                                ObjectMapper objectMapper) {
        this.aiService = aiService;
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = RabbitMQConstants.AI_QUEUE, ackMode = "MANUAL")
    public void handleAIGenerate(AIGenerateMessage msg, Channel channel,
                                  @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        log.info("Received AI generation request for plan {}", msg.getPlanId());

        try {
            aiService.generatePlanTasks(msg.getPlanId(), msg.getUserId(),
                    msg.getRawInput(), msg.getPrompt());

            // ACK on success
            channel.basicAck(deliveryTag, false);
            log.info("AI generation completed for plan {}", msg.getPlanId());

        } catch (Exception e) {
            log.error("AI generation failed for plan {}, retry count={}",
                    msg.getPlanId(), msg.getRetryCount(), e);

            try {
                if (msg.getRetryCount() < 3) {
                    // Retry with backoff
                    msg.setRetryCount(msg.getRetryCount() + 1);
                    rabbitTemplate.convertAndSend(
                            RabbitMQConstants.AI_EXCHANGE,
                            RabbitMQConstants.AI_ROUTING_KEY,
                            msg);
                    channel.basicAck(deliveryTag, false);
                    log.info("Re-queued AI generation for plan {}, retry {}",
                            msg.getPlanId(), msg.getRetryCount());
                } else {
                    // Max retries exceeded, reject and send to DLQ
                    channel.basicReject(deliveryTag, false);
                    log.error("AI generation exhausted retries for plan {}, sent to DLQ",
                            msg.getPlanId());
                }
            } catch (IOException ex) {
                log.error("Failed to handle retry for plan {}", msg.getPlanId(), ex);
            }
        }
    }
}
