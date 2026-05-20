package com.intellishare.file.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "file_versions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private FileMetadata file;

    private int versionNumber;

    private String storedFileName; // UUID here

    //private String storeFilepath;

    @Column(nullable = false)
    private String s3Key;
    private Long fileSize;

    private String contentType;

    private String hash;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
