package com.intellishare.file.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ConfirmUploadRequest {

    @NotNull
    private Long fileId;

    @NotBlank
    private String key;

    @NotBlank
    private String storedFileName;

    @NotBlank
    private String contentType;

    @NotNull
    private Long size;
}
