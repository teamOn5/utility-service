package com.teamon5.livepick.inquiry.application.dto;

import com.teamon5.livepick.inquiry.domain.enums.InquiryMediaPurpose;
import com.teamon5.livepick.inquiry.domain.model.InquiryMedia;

import java.time.LocalDateTime;

public record MediaCompleteResult(
        String mediaId,
        String mediaKey,
        String fileUrl,
        String originalFileName,
        String contentType,
        long fileSize,
        InquiryMediaPurpose purpose,
        LocalDateTime createdAt
) {

    public static MediaCompleteResult from(InquiryMedia media) {
        return new MediaCompleteResult(
                media.getMediaUuid(),
                media.getObjectKey(),
                "/api/v1/inquiries/media/" + media.getMediaUuid(),
                media.getOriginalFileName(),
                media.getContentType(),
                media.fileSizeOrZero(),
                media.getPurpose(),
                media.getCreatedAt()
        );
    }
}
