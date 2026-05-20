package com.intellishare.file.service;

import com.intellishare.audit.AuditService;
import com.intellishare.auth.entity.User;
import com.intellishare.auth.repository.UserRepository;
import com.intellishare.common.exception.ResourceNotFoundException;
import com.intellishare.file.entity.FileVersion;
import com.intellishare.file.repository.FileMetadataRepository;
import com.intellishare.file.entity.FileMetadata;
import com.intellishare.file.repository.FileVersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ByteArrayResource;

import java.io.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;

import static java.nio.file.Files.getOwner;

@Service
@RequiredArgsConstructor
public class FileService {

    private final S3Service s3Service;
   // private final EncryptionService encryptionService;
    private final FileMetadataRepository fileMetadataRepository;
    //private final FileVersion fileVersion;
    private final UserRepository userRepository;
    private final FileVersionRepository fileVersionRepository;
   // private static final String UPLOAD_DIR = "D:/uploads/";
   private final AuditService auditService;

   //upload file with file versioning
   public String upload(MultipartFile file, User user) throws Exception {

       FileMetadata meta = fileMetadataRepository
               .findByOriginalFileNameAndOwner(file.getOriginalFilename(), user)
               .orElse(null);

       if (meta == null) {
           meta = FileMetadata.builder()
                   .originalFileName(file.getOriginalFilename())
                   .owner(user)
                   .uploadedAt(LocalDateTime.now())
                   .build();

           fileMetadataRepository.save(meta);
       }

       int versionID = fileVersionRepository
               .findTopByFileOrderByVersionNumberDesc(meta)
               .map(v -> v.getVersionNumber() + 1)
               .orElse(1);

       String storedFileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

    //   ByteArrayOutputStream encryptedOutput = new ByteArrayOutputStream();

// encrypt file
      // encryptionService.encrypt(file.getInputStream(), encryptedOutput);

// generate S3 key(file address)
       String key = "files/" + meta.getId() + "/" + storedFileName;

// upload to S3
       s3Service.uploadFile(
               key,
              file.getInputStream(),
               file.getSize()
       );

       MessageDigest digest = MessageDigest.getInstance("SHA-256");
       String hash = Base64.getEncoder()
               .encodeToString(digest.digest(file.getBytes()));

       FileVersion version = FileVersion.builder()
               .file(meta)
               .versionNumber(versionID)
               .storedFileName(storedFileName)
               .s3Key(key)
               .fileSize(file.getSize())
               .contentType(file.getContentType())
               .hash(hash)
               .createdAt(LocalDateTime.now())
               .build();

       fileVersionRepository.save(version);

       meta.setLatestVersionId(version.getId());
       fileMetadataRepository.save(meta);

       return "Uploaded version v" + versionID;
   }
    // GET MY FILES
    public List<FileMetadata> getUserFiles(User user) {
        return fileMetadataRepository
                .findByOwnerAndDeletedFalseAndUploadedTrue(user);
    }

    //  GET FILE BY ID
    @Cacheable(value = "fileMetadata", key = "#id")
    public FileMetadata getFileById(Long id) {

        System.out.println("Fetching from DB...");

        return fileMetadataRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));
    }
    //SHARE FILE
    public void shareFile(Long fileId, User owner, String email) {

        FileMetadata file = getFileById(fileId);

        if (!file.getOwner().getId().equals(owner.getId())) {
            throw new RuntimeException("Only owner can share");
        }

        User target = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!file.getSharedWith().contains(target)) {
            file.getSharedWith().add(target);
        }

        fileMetadataRepository.save(file);
        auditService.log(
                "SHARE",
                file.getOriginalFileName(),
                owner.getEmail(),
                "Shared with " + target.getEmail()
        );
    }

   //DOWNLOAD FILE
   public Resource downloadFile(Long fileId, User user) throws IOException {

       FileMetadata file = getFileById(fileId);

       boolean isOwner = file.getOwner().getId().equals(user.getId());

       boolean isShared = file.getSharedWith()
               .stream()
               .anyMatch(u -> u.getId().equals(user.getId()));

       if (!isOwner && !isShared) {
           throw new RuntimeException("Access Denied");
       }

       // get latest version
       FileVersion version = fileVersionRepository
               .findById(file.getLatestVersionId())
               .orElseThrow(() -> new RuntimeException("Version not found"));

       InputStream s3Stream = s3Service.downloadFile(version.getS3Key());

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        s3Stream.transferTo(output);
//       encryptionService.decrypt(s3Stream, output);
       auditService.log(
               "DOWNLOAD",
               file.getOriginalFileName(),
               user.getEmail(),
               "Downloaded latest version"
       );
       return new ByteArrayResource(output.toByteArray());
   }
   //REMOVE ACCESS
   public void removeAccess(Long fileId, User owner, Long targetUserId) {

       FileMetadata file = getFileById(fileId);

       if (!file.getOwner().getId().equals(owner.getId())) {
           throw new RuntimeException("Only owner can remove access");
       }

       file.getSharedWith()
               .removeIf(u -> u.getId().equals(targetUserId));

       fileMetadataRepository.save(file);
   }
//FILES AHRED WITH ME
    public List<FileMetadata> getFilesSharedWithUser(User user) {

        return fileMetadataRepository.findAll()
                .stream()
                .filter(FileMetadata::isUploaded)
                .filter(file ->
                        file.getSharedWith()
                                .stream()
                                .anyMatch(u -> u.getId().equals(user.getId()))
                )
                .toList();
   }

    public FileVersion getLatestVersion(Long fileId) {
        FileMetadata file = getFileById(fileId);

        return fileVersionRepository
                .findById(file.getLatestVersionId())
                .orElseThrow(() -> new RuntimeException("Version not found"));
    }

    @CacheEvict(value = "fileMetadata", key = "#id")
    public Optional<String> deleteFile(Long fileId, User owner) {

        FileMetadata fileMeta = fileMetadataRepository.findById(fileId)
                .orElseThrow(() ->
                        new RuntimeException("File not found"));

        // owner check
        if (!fileMeta.getOwner().getId().equals(owner.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        // latest version
        FileVersion latestVersion =
                fileVersionRepository
                        .findTopByFileOrderByVersionNumberDesc(fileMeta)
                        .orElseThrow(() ->
                                new RuntimeException("File version not found"));

        // delete from S3
        s3Service.deleteFile(latestVersion.getS3Key());

        // get all versions
        List<FileVersion> versions =
                fileVersionRepository.findByFile(fileMeta);

        // delete versions from DB
        fileVersionRepository.deleteAll(versions);

        // delete metadata
        fileMetadataRepository.delete(fileMeta);
        auditService.log(
                "DELETE",
                fileMeta.getOriginalFileName(),
                owner.getEmail(),
                "File deleted"
        );
        return Optional.of("File deleted successfully");
    }

    public Map<String, String> generateUploadUrl(
            String fileName,
            String contentType,
            User user
    ) {
        System.out.println("SIGNED CONTENT TYPE = " + contentType);
        // check if file already exists
        FileMetadata meta = fileMetadataRepository
                .findByOriginalFileNameAndOwner(fileName, user)
                .orElse(null);

        // create metadata if not exists
        if (meta == null) {

            meta = FileMetadata.builder()
                    .originalFileName(fileName)
                    .owner(user)
                    .uploaded(false)
                    .uploadedAt(LocalDateTime.now())
                    .build();

            fileMetadataRepository.save(meta);
        }

        // calculate next version
        int versionNumber = fileVersionRepository
                .findTopByFileOrderByVersionNumberDesc(meta)
                .map(v -> v.getVersionNumber() + 1)
                .orElse(1);

        // unique stored filename
        String storedFileName =
                UUID.randomUUID() + "_" + fileName;

        // generate S3 key
        String key =
                "files/" + meta.getId() + "/" + storedFileName;

        // generate pre-signed upload URL
        String uploadUrl =
                s3Service.generateUploadUrl(key, contentType);

        // response
        Map<String, String> response = new HashMap<>();

        response.put("uploadUrl", uploadUrl);
        response.put("key", key);
        response.put("version", "v" + versionNumber);

        // IMPORTANT for confirm-upload
        response.put("fileId", meta.getId().toString());
        response.put("storedFileName", storedFileName);
//        System.out.println("uploadUrl"+ uploadUrl);
//        System.out.println("key"+ key);
//        System.out.println("version"+ "v" + versionNumber);
//        System.out.println("fileId"+ meta.getId().toString());

        return response;
    }

    public void confirmUpload(
            Long fileId,
            String key,
            String storedFileName,
            String contentType,
            Long size
    ) {

        FileMetadata meta = getFileById(fileId);
        meta.setUploaded(true);
        meta.setLatestFileSize(size);
        int versionNumber = fileVersionRepository
                .findTopByFileOrderByVersionNumberDesc(meta)
                .map(v -> v.getVersionNumber() + 1)
                .orElse(1);

        FileVersion version = FileVersion.builder()
                .file(meta)
                .versionNumber(versionNumber)
                .storedFileName(storedFileName)
                .s3Key(key)
                .contentType(contentType)
                .fileSize(size)
                .createdAt(LocalDateTime.now())
                .build();

        fileVersionRepository.save(version);

        meta.setLatestVersionId(version.getId());

        fileMetadataRepository.save(meta);
        auditService.log(
                "UPLOAD",
                meta.getOriginalFileName(),
                meta.getOwner().getEmail(),
                "Uploaded version v" + versionNumber
        );
    }
}