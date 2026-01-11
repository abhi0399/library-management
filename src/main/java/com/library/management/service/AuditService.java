package com.library.management.service;

import com.library.management.entity.AuditLog;
import com.library.management.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuditService {

    private static final Logger logger = LoggerFactory.getLogger(AuditService.class);
    private static final String AUDIT_CHANNEL = "audit_channel";

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public void logAction(String action, String performedBy, String details, String entityType, Long entityId) {
        AuditLog auditLog = new AuditLog();
        auditLog.setId(UUID.randomUUID().toString());
        auditLog.setAction(action);
        auditLog.setPerformedBy(performedBy);
        auditLog.setTimestamp(LocalDateTime.now());
        auditLog.setDetails(details);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);

        // Publish to Redis Pub/Sub
        try {
            redisTemplate.convertAndSend(AUDIT_CHANNEL, auditLog);
            logger.info("Audit log published to Redis channel: {}", action);
        } catch (Exception e) {
            logger.error("Error publishing audit log to Redis: {}", e.getMessage());
        }

        // Persist to MongoDB
        try {
            auditLogRepository.save(auditLog);
            logger.info("Audit log saved to MongoDB: {}", action);
        } catch (Exception e) {
            logger.error("Error saving audit log to MongoDB: {}", e.getMessage());
        }
    }
}
