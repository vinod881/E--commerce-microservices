package com.ecommerce.notificationservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller to support inspection and manual replay of messages from the Dead Letter Queue (DLQ).
 */
@RestController
@RequestMapping("/api/notify/dlq")
public class DlqReplayController {

    private static final Logger log = LoggerFactory.getLogger(DlqReplayController.class);

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @PostMapping("/replay")
    public ResponseEntity<Map<String, Object>> replayDlqMessage(
            @RequestParam String targetTopic,
            @RequestParam(required = false) String key,
            @RequestBody String messagePayload) {

        log.info("Manual DLQ replay initiated for topic: {}", targetTopic);
        try {
            kafkaTemplate.send(targetTopic, key != null ? key : "replay", messagePayload);
            return ResponseEntity.ok(Map.of(
                    "status", "SUCCESS",
                    "message", "Message re-published to " + targetTopic,
                    "targetTopic", targetTopic
            ));
        } catch (Exception e) {
            log.error("Failed to replay DLQ message to {}: {}", targetTopic, e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of(
                    "status", "ERROR",
                    "error", e.getMessage()
            ));
        }
    }
}
