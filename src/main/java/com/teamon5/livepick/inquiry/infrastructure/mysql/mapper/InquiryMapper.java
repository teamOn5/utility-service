package com.teamon5.livepick.inquiry.infrastructure.mysql.mapper;

import com.teamon5.livepick.inquiry.domain.model.Inquiry;
import com.teamon5.livepick.inquiry.infrastructure.mysql.entity.InquiryEntity;

public final class InquiryMapper {

    private InquiryMapper() {
    }

    public static InquiryEntity toEntity(Inquiry inquiry) {
        return InquiryEntity.builder()
                .publicId(inquiry.getPublicId())
                .inquiryNo(inquiry.getInquiryNo())
                .userUuid(inquiry.getUserUuid())
                .inquiryType(inquiry.getInquiryType())
                .storeUuid(inquiry.getStoreUuid())
                .subtype(inquiry.getSubtype())
                .relatedOrderUuid(inquiry.getRelatedOrderUuid())
                .relatedOrderNo(inquiry.getRelatedOrderNo())
                .relatedOrderItemUuid(inquiry.getRelatedOrderItemUuid())
                .relatedProductUuid(inquiry.getRelatedProductUuid())
                .title(inquiry.getTitle())
                .content(inquiry.getContent())
                .status(inquiry.getStatus())
                .answerDraftContent(inquiry.getAnswerDraftContent())
                .answerDraftNotifyCustomer(inquiry.isAnswerDraftNotifyCustomer())
                .answerDraftUpdatedAt(inquiry.getAnswerDraftUpdatedAt())
                .replyContent(inquiry.getReplyContent())
                .repliedByUserUuid(inquiry.getRepliedByUserUuid())
                .repliedByDisplayName(inquiry.getRepliedByDisplayName())
                .replyNotifyCustomer(inquiry.isReplyNotifyCustomer())
                .repliedAt(inquiry.getRepliedAt())
                .build();
    }

    public static Inquiry toDomain(InquiryEntity entity) {
        return Inquiry.restore()
                .id(entity.getId())
                .publicId(entity.getPublicId())
                .inquiryNo(entity.getInquiryNo())
                .userUuid(entity.getUserUuid())
                .inquiryType(entity.getInquiryType())
                .storeUuid(entity.getStoreUuid())
                .subtype(entity.getSubtype())
                .relatedOrderUuid(entity.getRelatedOrderUuid())
                .relatedOrderNo(entity.getRelatedOrderNo())
                .relatedOrderItemUuid(entity.getRelatedOrderItemUuid())
                .relatedProductUuid(entity.getRelatedProductUuid())
                .title(entity.getTitle())
                .content(entity.getContent())
                .status(entity.getStatus())
                .answerDraftContent(entity.getAnswerDraftContent())
                .answerDraftNotifyCustomer(entity.isAnswerDraftNotifyCustomer())
                .answerDraftUpdatedAt(entity.getAnswerDraftUpdatedAt())
                .replyContent(entity.getReplyContent())
                .repliedByUserUuid(entity.getRepliedByUserUuid())
                .repliedByDisplayName(entity.getRepliedByDisplayName())
                .replyNotifyCustomer(entity.isReplyNotifyCustomer())
                .repliedAt(entity.getRepliedAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
