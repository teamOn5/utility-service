package com.teamon5.livepick.inquiry.application.dto;

import com.teamon5.livepick.inquiry.domain.enums.InquiryMediaPurpose;

public record UploadUrlCommand(
        String userUuid,
        String originalFileName,
        String contentType,
        long fileSize,
        InquiryMediaPurpose purpose
) {
}
