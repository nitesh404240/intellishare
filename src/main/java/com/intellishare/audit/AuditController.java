package com.intellishare.audit;

import com.intellishare.audit.AuditLogRepository;
import com.intellishare.audit.AuditLog;

import com.intellishare.audit.AuditLogRepository;
import com.intellishare.common.response.ApiResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditLogRepository auditLogRepository;


    @GetMapping
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAuditLogs() {

        List<AuditLog> logs =
                auditLogRepository.findAll();
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Fetched audit logs",
                        logs
                )
        );
    }
}