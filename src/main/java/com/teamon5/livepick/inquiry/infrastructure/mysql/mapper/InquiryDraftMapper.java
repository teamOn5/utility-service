package com.teamon5.livepick.inquiry.infrastructure.mysql.mapper;

import com.teamon5.livepick.inquiry.domain.model.InquiryDraft;
import com.teamon5.livepick.inquiry.infrastructure.mysql.entity.InquiryDraftEntity;

import java.util.ArrayList;

public final class InquiryDraftMapper {

    private InquiryDraftMapper() {
    }

    public static InquiryDraftEntity toEntity(InquiryDraft draft) {
        return InquiryDraftEntity.builder()
                .publicId(draft.getPublicId())
                .draftType(draft.getDraftType())
                .userUuid(draft.getUserUuid())
                .inquiryId(draft.getInquiryId())
                .inquiryType(draft.getInquiryType())
                .storeUuid(draft.getStoreUuid())
                .subtype(draft.getSubtype())
                .relatedOrderUuid(draft.getRelatedOrderUuid())
                .relatedOrderNo(draft.getRelatedOrderNo())
                .relatedOrderItemUuid(draft.getRelatedOrderItemUuid())
                .relatedProductUuid(draft.getRelatedProductUuid())
                .title(draft.getTitle())
                .content(draft.getContent())
                .replyNotifyCustomer(draft.isReplyNotifyCustomer())
                .mediaIds(new ArrayList<>(draft.getMediaIds()))
                .build();
    }

    public static InquiryDraft toDomain(InquiryDraftEntity entity) {
        return InquiryDraft.restore()
                .id(entity.getId())
                .publicId(entity.getPublicId())
                .draftType(entity.getDraftType())
                .userUuid(entity.getUserUuid())
                .inquiryId(entity.getInquiryId())
                .inquiryType(entity.getInquiryType())
                .storeUuid(entity.getStoreUuid())
                .subtype(entity.getSubtype())
                .relatedOrderUuid(entity.getRelatedOrderUuid())
                .relatedOrderNo(entity.getRelatedOrderNo())
                .relatedOrderItemUuid(entity.getRelatedOrderItemUuid())
                .relatedProductUuid(entity.getRelatedProductUuid())
                .title(entity.getTitle())
                .content(entity.getContent())
                .replyNotifyCustomer(entity.isReplyNotifyCustomer())
                .mediaIds(new ArrayList<>(entity.getMediaIds()))
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
