package com.teamon5.livepick.inquiry.domain.model;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.inquiry.domain.enums.InquiryMediaPurpose;
import com.teamon5.livepick.inquiry.domain.enums.InquiryMediaStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquiryMediaType;
import com.teamon5.livepick.inquiry.error.InquiryErrorCode;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Getter
@Builder(access = AccessLevel.PUBLIC, builderMethodName = "restore")
public class InquiryMedia {

    public static final long MAX_FILE_SIZE = 20L * 1024 * 1024;
    public static final long UPLOAD_TICKET_MINUTES = 5;

    private Long id;
    private String mediaUuid;
    private InquiryMediaType mediaType;
    private InquiryMediaPurpose purpose;
    private InquiryMediaStatus status;
    private String fullPath;
    private String originalFileName;
    private String objectKey;
    private String contentType;
    private Long fileSize;
    private String uploadId;
    private String uploaderUuid;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 업로드 티켓 발급 (PENDING)
    public static InquiryMedia issue(
            InquiryMediaType mediaType,
            InquiryMediaPurpose purpose,
            String originalFileName,
            String objectKey,
            String contentType,
            long fileSize,
            String uploaderUuid,
            LocalDateTime issuedAt
    ) {
        if (!mediaType.supports(contentType)) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_CONTENT_TYPE_NOT_ALLOWED);
        }
        if (fileSize <= 0 || fileSize > MAX_FILE_SIZE) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_FILE_SIZE_EXCEEDED);
        }

        return InquiryMedia.restore()
                .mediaUuid(UUID.randomUUID().toString())
                .mediaType(mediaType)
                .purpose(purpose)
                .status(InquiryMediaStatus.PENDING)
                .originalFileName(originalFileName)
                .objectKey(objectKey)
                .contentType(contentType)
                .fileSize(fileSize)
                .uploadId(UUID.randomUUID().toString())
                .uploaderUuid(uploaderUuid)
                .expiresAt(issuedAt.plusMinutes(UPLOAD_TICKET_MINUTES))
                .build();
    }

    // 업로드 완료 (COMPLETED)
    public void complete(String uploaderUuid, String fullPath, LocalDateTime completedAt) {
        if (isCompleted()) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_ALREADY_COMPLETED);
        }
        if (!Objects.equals(this.uploaderUuid, uploaderUuid)) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_UPLOADER_MISMATCH);
        }
        if (isExpired(completedAt)) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_UPLOAD_EXPIRED);
        }

        this.fullPath = fullPath;
        this.status = InquiryMediaStatus.COMPLETED;
    }

    public boolean isCompleted() {
        return status == InquiryMediaStatus.COMPLETED;
    }

    public boolean isExpired(LocalDateTime now) {
        return expiresAt != null && now.isAfter(expiresAt);
    }

    public long fileSizeOrZero() {
        if (fileSize == null) {
            return 0L;
        }
        return fileSize;
    }
}
