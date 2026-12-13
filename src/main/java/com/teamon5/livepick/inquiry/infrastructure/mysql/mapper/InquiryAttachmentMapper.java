package com.teamon5.livepick.inquiry.infrastructure.mysql.mapper;

import com.teamon5.livepick.inquiry.domain.model.InquiryAttachment;
import com.teamon5.livepick.inquiry.infrastructure.mysql.entity.InquiryAttachmentEntity;

public final class InquiryAttachmentMapper {

    private InquiryAttachmentMapper() {
    }

    public static InquiryAttachmentEntity toEntity(InquiryAttachment attachment) {
        return InquiryAttachmentEntity.builder()
                .inquiryId(attachment.getInquiryId())
                .mediaId(attachment.getMediaId())
                .attachTarget(attachment.getAttachTarget())
                .sortOrder(attachment.getSortOrder())
                .build();
    }

    public static InquiryAttachment toDomain(InquiryAttachmentEntity entity) {
        return InquiryAttachment.restore(
                entity.getInquiryId(),
                entity.getMediaId(),
                entity.getAttachTarget(),
                entity.getSortOrder()
        );
    }
}
