package com.intellishare.audit;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public void log(
            String action,
            String fileName,
            String userEmail,
            String details
    ) {

        AuditLog log = AuditLog.builder()
                .action(action)
                .fileName(fileName)
                .performedBy(userEmail)
                .timestamp(LocalDateTime.now())
                .details(details)
                .build();

        auditLogRepository.save(log);
    }
}