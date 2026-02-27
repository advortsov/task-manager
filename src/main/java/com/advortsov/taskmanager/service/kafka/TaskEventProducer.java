package com.advortsov.taskmanager.service.kafka;

import com.advortsov.taskmanager.dto.TaskEventDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskEventProducer {

    private final KafkaTemplate<String, TaskEventDto> kafkaTemplate;

    @Value("${spring.kafka.topic.task-events:task-events}")
    private String topic;

    public void sendTaskEvent(TaskEventDto event) {
        log.info("Sending task event to Kafka: {}", event);
        try {
            kafkaTemplate.send(topic, String.valueOf(event.getTaskId()), event)
                    .whenComplete((result, ex) -> {
                        if (ex == null) {
                            log.info("Task event sent successfully: {}, offset: {}",
                                    event, result.getRecordMetadata().offset());
                        } else {
                            log.error("Failed to send task event: {}", event, ex);
                        }
                    });
        } catch (Exception e) {
            log.error("Error sending task event to Kafka", e);
        }
    }
}