package com.intellishare.file.controller;

import com.intellishare.auth.entity.User;
import com.intellishare.common.response.ApiResponse;
import com.intellishare.file.dto.ConfirmUploadRequest;
import com.intellishare.file.dto.UploadUrlRequest;
import com.intellishare.file.entity.FileMetadata;
import com.intellishare.file.entity.FileVersion;
import com.intellishare.file.service.FileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    //
    // upload file
    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<String>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal User user
    ) throws Exception {

        String result = fileService.upload(file, user);

        return ResponseEntity.ok(
                ApiResponse.success("File uploaded successfully", result)
        );
    }

    /** JSON body — typical SPA / axios default. */
    @PostMapping(value = "/upload-url", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<Map<String, String>>> generateUploadUrlJson(
            @Valid @RequestBody UploadUrlRequest body,
            @AuthenticationPrincipal User user
    ) {
        System.out.println("body"+body);
        Map<String, String> response =
                fileService.generateUploadUrl(body.getFileName(), body.getContentType(), user);
        return ResponseEntity.ok(ApiResponse.success("Upload URL generated", response));
    }

    /** Form fields or query params — typical Postman "form-urlencoded" / Params. */
    @PostMapping(value = "/upload-url", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<ApiResponse<Map<String, String>>> generateUploadUrlForm(
            @RequestParam String fileName,
            @RequestParam String contentType,
            @AuthenticationPrincipal User user
    ) {
        Map<String, String> response =
                fileService.generateUploadUrl(fileName, contentType, user);
        return ResponseEntity.ok(ApiResponse.success("Upload URL generated", response));
    }
    @PostMapping("/upload-url")
    public ResponseEntity<ApiResponse<Map<String, String>>> generateUploadUrl(
            @RequestParam String fileName,
            @RequestParam String contentType,
            @AuthenticationPrincipal User user
    ) {

        Map<String, String> response =
                fileService.generateUploadUrl(
                        fileName,
                        contentType,
                        user
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Upload URL generated",
                        response
                )
        );
    }

    /** Postman "form-data" (multipart) without a file part. */
    @PostMapping(value = "/upload-url", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Map<String, String>>> generateUploadUrlMultipart(
            @RequestParam String fileName,
            @RequestParam String contentType,
            @AuthenticationPrincipal User user
    ) {
        Map<String, String> response =
                fileService.generateUploadUrl(fileName, contentType, user);
        return ResponseEntity.ok(ApiResponse.success("Upload URL generated", response));
    }

    //share file
    @PostMapping("/{fileId}/share")
    public ResponseEntity<ApiResponse<String>> shareFile(
            @PathVariable Long fileId,
            @AuthenticationPrincipal User user,
            @RequestParam String email
    ) {

        fileService.shareFile(fileId, user, email);

        return ResponseEntity.ok(
                ApiResponse.success("File shared successfully")
        );
    }

    // download file (version-aware)
    @GetMapping("/{fileId}/download")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable Long fileId,
            @AuthenticationPrincipal User user
    ) throws IOException {

        // get latest version instead of metadata fields
        FileVersion version = fileService.getLatestVersion(fileId);

        Resource resource = fileService.downloadFile(fileId, user);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(version.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + version.getStoredFileName() + "\"")
                .contentLength(resource.contentLength())
                .body(resource);
    }

    // remove access
    @DeleteMapping("/{fileId}/access")
    public ResponseEntity<ApiResponse<String>> removeAccess(
            @PathVariable Long fileId,
            @AuthenticationPrincipal User user,
            @RequestParam Long targetUserId
    ) {

        fileService.removeAccess(fileId, user, targetUserId);

        return ResponseEntity.ok(
                ApiResponse.success("Access removed successfully")
        );
    }
    @DeleteMapping("/{fileId}/delete")
    public ResponseEntity<ApiResponse<String>> deleteFile(
            @PathVariable Long fileId,
            @AuthenticationPrincipal User user
    ) {

        fileService.deleteFile(fileId, user);

        return ResponseEntity.ok(
                ApiResponse.success("File deleted successfully")
        );
    }

    //my files
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<FileMetadata>>> getMyFiles(
            @AuthenticationPrincipal User user
    ) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Fetched user files",
                        fileService.getUserFiles(user)
                )
        );
    }

    // shared with me
    @GetMapping("/shared")
    public ResponseEntity<ApiResponse<List<FileMetadata>>> getSharedFiles(
            @AuthenticationPrincipal User user
    ) {

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Fetched shared files",
                        fileService.getFilesSharedWithUser(user)
                )
        );
    }

    @PostMapping("/confirm-upload")
    public ResponseEntity<ApiResponse<String>> confirmUpload(

            @RequestParam Long fileId,

            @RequestParam String key,

            @RequestParam String storedFileName,

            @RequestParam String contentType,

            @RequestParam Long size
    ) {

        fileService.confirmUpload(
                fileId,
                key,
                storedFileName,
                contentType,
                size
        );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Upload confirmed"
                )
        );
    }}