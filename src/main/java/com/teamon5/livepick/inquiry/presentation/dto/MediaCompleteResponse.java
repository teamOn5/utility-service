package com.teamon5.livepick.inquiry.presentation.dto;

import com.teamon5.livepick.inquiry.application.dto.MediaCompleteResult;
import com.teamon5.livepick.inquiry.domain.enums.InquiryMediaPurpose;

import java.time.LocalDateTime;

public record MediaCompleteResponse(
        String mediaId,
        String mediaKey,
        String fileUrl,
        String originalFileName,
        String contentType,
        long fileSize,
        InquiryMediaPurpose purpose,
        LocalDateTime createdAt
) {

    public static MediaCompleteResponse from(MediaCompleteResult result) {
        return new MediaCompleteResponse(
                result.mediaId(),
                result.mediaKey(),
                result.fileUrl(),
                result.originalFileName(),
                result.contentType(),
                result.fileSize(),
                result.purpose(),
                result.createdAt()
        );
    }
}
