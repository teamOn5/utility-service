package com.teamon5.livepick.inquiry.presentation.dto;

import com.teamon5.livepick.inquiry.application.dto.UploadUrlCommand;
import com.teamon5.livepick.inquiry.domain.enums.InquiryMediaPurpose;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UploadUrlRequest(
        @NotBlank String originalFileName,
        @NotBlank String contentType,
        @NotNull Long fileSize,
        @NotNull InquiryMediaPurpose purpose
) {

    public UploadUrlCommand toCommand(String userUuid) {
        return new UploadUrlCommand(userUuid, originalFileName, contentType, fileSize, purpose);
    }
}
