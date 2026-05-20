package com.intellishare.audit;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ACTION TYPE
    // UPLOAD / DOWNLOAD / SHARE / DELETE
    private String action;

    // FILE NAME
    private String fileName;

    // WHO PERFORMED ACTION
    private String performedBy;

    // EXTRA DETAILS
    private String details;

    // EVENT TIME
    private LocalDateTime timestamp;
}
