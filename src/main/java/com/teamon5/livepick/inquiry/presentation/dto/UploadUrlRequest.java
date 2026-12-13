package com.teamon5.livepick.inquiry.presentation.dto;

import com.msa.common.core.type.UserRole;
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

    public UploadUrlCommand toCommand(String userUuid, UserRole role) {
        return new UploadUrlCommand(userUuid, role, originalFileName, contentType, fileSize, purpose);
    }
}
