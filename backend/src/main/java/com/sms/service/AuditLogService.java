package com.sms.service;

import com.sms.entity.AuditLog;
import com.sms.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Transactional
    public void logAction(Long userId, String username, String action, String entity, String entityId, String details, HttpServletRequest request) {
        try {
            String clientIp = "127.0.0.1";
            if (request != null) {
                String xfHeader = request.getHeader("X-Forwarded-For");
                if (xfHeader == null) {
                    clientIp = request.getRemoteAddr();
                } else {
                    clientIp = xfHeader.split(",")[0];
                }
            }

            AuditLog logEntry = AuditLog.builder()
                    .userId(userId)
                    .username(username)
                    .action(action)
                    .entity(entity)
                    .entityId(entityId)
                    .details(details)
                    .ipAddress(clientIp)
                    .build();

            auditLogRepository.save(logEntry);
        } catch (Exception e) {
            log.error("Failed to write audit log: {}", e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public com.sms.dto.PagedResponse<com.sms.dto.AuditLogDto> getAllAuditLogs(int page, int size) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(
                page, size, org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt")
        );
        org.springframework.data.domain.Page<AuditLog> logPage = auditLogRepository.findAll(pageable);
        java.util.List<com.sms.dto.AuditLogDto> content = logPage.getContent().stream()
                .map(this::mapToDto)
                .toList();

        return com.sms.dto.PagedResponse.of(
                content,
                logPage.getNumber(),
                logPage.getSize(),
                logPage.getTotalElements(),
                logPage.getTotalPages(),
                logPage.isLast()
        );
    }

    private com.sms.dto.AuditLogDto mapToDto(AuditLog log) {
        return com.sms.dto.AuditLogDto.builder()
                .id(log.getId())
                .userId(log.getUserId())
                .username(log.getUsername())
                .userEmail(log.getUsername())
                .action(log.getAction())
                .entity(log.getEntity())
                .entityName(log.getEntity())
                .entityId(log.getEntityId())
                .details(log.getDetails())
                .ipAddress(log.getIpAddress())
                .createdAt(log.getCreatedAt())
                .build();
    }
}
