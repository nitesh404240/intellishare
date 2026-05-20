package com.intellishare.file.repository;

import com.intellishare.file.entity.FileMetadata;
import com.intellishare.file.entity.FileVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.io.File;
import java.util.List;
import java.util.Optional;

public interface FileVersionRepository extends JpaRepository<FileVersion, Long> {

    Optional<FileVersion>findTopByFileOrderByVersionNumberDesc(FileMetadata file);

    List<FileVersion> findByFile(FileMetadata file);
}
