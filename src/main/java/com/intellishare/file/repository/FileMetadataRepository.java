package com.intellishare.file.repository;

import com.intellishare.auth.entity.User;
import com.intellishare.file.entity.FileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.io.File;
import java.util.List;
import java.util.Optional;

public interface FileMetadataRepository extends JpaRepository<FileMetadata , Long> {
//    List<FileMetadata> findByOwner(User user);
//
List<FileMetadata> findByOwnerAndDeletedFalse(User user);

    @Query("""
    SELECT DISTINCT f
    FROM FileMetadata f
    JOIN FETCH f.sharedWith u
    LEFT JOIN FETCH f.owner
    WHERE u.id = :userId
""")
    List<FileMetadata> findFilesSharedWithUser(@Param("userId") Long userId);


    Optional<FileMetadata> findByOriginalFileNameAndOwner(String fileName, User owner);

    @Query("""
    SELECT DISTINCT f
    FROM FileMetadata f
    LEFT JOIN FETCH f.owner
    LEFT JOIN FETCH f.sharedWith
    WHERE f.owner = :user
    AND f.deleted = false
    AND f.uploaded = true
""")
    List<FileMetadata> findByOwnerAndDeletedFalseAndUploadedTrue(@Param("user") User user);


}
