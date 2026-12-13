package com.teamon5.livepick.inquiry.application.dto;

import com.msa.common.core.type.UserRole;
import com.teamon5.livepick.inquiry.domain.enums.InquiryMediaPurpose;

public record UploadUrlCommand(
        String userUuid,
        UserRole role,
        String originalFileName,
        String contentType,
        long fileSize,
        InquiryMediaPurpose purpose
) {
}
