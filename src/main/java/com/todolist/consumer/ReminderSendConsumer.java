package com.todolist.consumer;

import com.rabbitmq.client.Channel;
import com.todolist.constant.RabbitMQConstants;
import com.todolist.dto.message.ReminderMessage;
import com.todolist.entity.Reminder;
import com.todolist.enums.ReminderStatus;
import com.todolist.mapper.ReminderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
@Slf4j
public class ReminderSendConsumer {

    private final ReminderMapper reminderMapper;
    private final RabbitTemplate rabbitTemplate;

    public ReminderSendConsumer(ReminderMapper reminderMapper,
                                RabbitTemplate rabbitTemplate) {
        this.reminderMapper = reminderMapper;
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = RabbitMQConstants.REMINDER_QUEUE, ackMode = "MANUAL")
    public void handleReminder(ReminderMessage msg, Channel channel,
                                @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        log.info("Processing reminder {} for task '{}'", msg.getReminderId(), msg.getTaskTitle());

        try {
            // Idempotency check: query DB to ensure reminder is still PENDING
            Reminder reminder = reminderMapper.selectById(msg.getReminderId());
            if (reminder == null) {
                log.warn("Reminder {} not found in DB, discarding", msg.getReminderId());
                channel.basicAck(deliveryTag, false);
                return;
            }

            if (!ReminderStatus.PENDING.name().equals(reminder.getStatus())) {
                log.info("Reminder {} already processed (status={}), discarding duplicate",
                        msg.getReminderId(), reminder.getStatus());
                channel.basicAck(deliveryTag, false);
                return;
            }

            // Send push notification (in production, use Firebase Admin SDK)
            sendPushNotification(msg);

            // Update status to SENT
            reminder.setStatus(ReminderStatus.SENT.name());
            reminder.setSentAt(LocalDateTime.now());
            reminderMapper.updateById(reminder);

            channel.basicAck(deliveryTag, false);
            log.info("Reminder {} sent successfully", msg.getReminderId());

        } catch (Exception e) {
            log.error("Failed to send reminder {}", msg.getReminderId(), e);

            try {
                if (msg.getRetryCount() < 3) {
                    // Exponential backoff: 2^retryCount minutes
                    msg.setRetryCount(msg.getRetryCount() + 1);
                    long retryDelay = (long) Math.pow(2, msg.getRetryCount()) * 60 * 1000;

                    rabbitTemplate.convertAndSend(
                            RabbitMQConstants.REMINDER_EXCHANGE,
                            RabbitMQConstants.REMINDER_ROUTING_KEY,
                            msg,
                            m -> {
                                m.getMessageProperties().setDelayLong(retryDelay);
                                return m;
                            }
                    );
                    channel.basicAck(deliveryTag, false);
                    log.info("Retrying reminder {} (attempt {})", msg.getReminderId(), msg.getRetryCount());
                } else {
                    // Max retries exhausted
                    Reminder reminder = reminderMapper.selectById(msg.getReminderId());
                    if (reminder != null) {
                        reminder.setStatus(ReminderStatus.FAILED.name());
                        reminder.setRetryCount(msg.getRetryCount());
                        reminderMapper.updateById(reminder);
                    }
                    throw new AmqpRejectAndDontRequeueException("Max retries exceeded for reminder "
                            + msg.getReminderId());
                }
            } catch (IOException ex) {
                log.error("Failed to handle retry for reminder {}", msg.getReminderId(), ex);
                throw new AmqpRejectAndDontRequeueException("Failed to handle retry", ex);
            }
        }
    }

    private void sendPushNotification(ReminderMessage msg) {
        // In production: integrate Firebase Cloud Messaging (FCM)
        // FirebaseMessaging.getInstance().send(Message.builder()
        //     .setToken(deviceToken)
        //     .setNotification(Notification.builder()
        //         .setTitle("Study Reminder: " + msg.getTaskTitle())
        //         .setBody(msg.getMessage())
        //         .build())
        //     .build());
        log.info("[PUSH] To user {}: Study Reminder - {} | {}", msg.getUserId(),
                msg.getTaskTitle(), msg.getMessage());
    }
}
