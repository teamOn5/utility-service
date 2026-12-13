package com.teamon5.livepick.inquiry.infrastructure.mysql.mapper;

import com.teamon5.livepick.inquiry.domain.model.InquiryMedia;
import com.teamon5.livepick.inquiry.infrastructure.mysql.entity.InquiryMediaEntity;

public final class InquiryMediaMapper {

    private InquiryMediaMapper() {
    }

    public static InquiryMediaEntity toEntity(InquiryMedia media) {
        return InquiryMediaEntity.builder()
                .mediaUuid(media.getMediaUuid())
                .mediaType(media.getMediaType())
                .purpose(media.getPurpose())
                .status(media.getStatus())
                .fullPath(media.getFullPath())
                .originalFileName(media.getOriginalFileName())
                .objectKey(media.getObjectKey())
                .contentType(media.getContentType())
                .fileSize(media.getFileSize())
                .uploadId(media.getUploadId())
                .uploaderUuid(media.getUploaderUuid())
                .expiresAt(media.getExpiresAt())
                .build();
    }

    public static InquiryMedia toDomain(InquiryMediaEntity entity) {
        return InquiryMedia.restore()
                .id(entity.getId())
                .mediaUuid(entity.getMediaUuid())
                .mediaType(entity.getMediaType())
                .purpose(entity.getPurpose())
                .status(entity.getStatus())
                .fullPath(entity.getFullPath())
                .originalFileName(entity.getOriginalFileName())
                .objectKey(entity.getObjectKey())
                .contentType(entity.getContentType())
                .fileSize(entity.getFileSize())
                .uploadId(entity.getUploadId())
                .uploaderUuid(entity.getUploaderUuid())
                .expiresAt(entity.getExpiresAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
