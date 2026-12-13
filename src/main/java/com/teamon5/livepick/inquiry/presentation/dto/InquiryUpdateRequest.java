package com.teamon5.livepick.inquiry.presentation.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.teamon5.livepick.inquiry.application.dto.InquiryUpdateCommand;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquirySubtype;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

// 보낸 필드만 바꾼다. 필드를 보냈는지(sentFields)와 값(null 포함)을 함께 기록해서
// "보내지 않음"과 "null로 보내 연동 해제"를 구분한다.
public class InquiryUpdateRequest {

    private final Set<String> sentFields = new HashSet<>();
    private InquirySubtype type;
    private UUID orderId;
    private String orderNo;
    private UUID orderItemId;
    private UUID productId;
    private String title;
    private String content;
    private List<UUID> attachmentMediaIds;
    private InquiryStatus status;

    @JsonSetter("type")
    public void setType(InquirySubtype type) {
        markSent("type");
        this.type = type;
    }

    @JsonSetter("orderId")
    public void setOrderId(UUID orderId) {
        markSent("orderId");
        this.orderId = orderId;
    }

    @JsonSetter("orderNo")
    public void setOrderNo(String orderNo) {
        markSent("orderNo");
        this.orderNo = orderNo;
    }

    @JsonSetter("orderItemId")
    public void setOrderItemId(UUID orderItemId) {
        markSent("orderItemId");
        this.orderItemId = orderItemId;
    }

    @JsonSetter("productId")
    public void setProductId(UUID productId) {
        markSent("productId");
        this.productId = productId;
    }

    @JsonSetter("title")
    public void setTitle(String title) {
        markSent("title");
        this.title = title;
    }

    @JsonSetter("content")
    public void setContent(String content) {
        markSent("content");
        this.content = content;
    }

    @JsonSetter("attachmentMediaIds")
    public void setAttachmentMediaIds(List<UUID> attachmentMediaIds) {
        markSent("attachmentMediaIds");
        this.attachmentMediaIds = attachmentMediaIds;
    }

    // DRAFT(임시저장 유지) 또는 WAITING(발행). 발행된 문의를 DRAFT로 되돌릴 수는 없다.
    @JsonSetter("status")
    public void setStatus(InquiryStatus status) {
        markSent("status");
        this.status = status;
    }

    public InquiryUpdateCommand toCommand(String userUuid, String inquiryId) {
        return new InquiryUpdateCommand(
                userUuid,
                inquiryId,
                Set.copyOf(sentFields),
                type,
                toStr(orderId),
                orderNo,
                toStr(orderItemId),
                toStr(productId),
                title,
                content,
                attachmentMediaIds == null ? List.of() : attachmentMediaIds.stream().map(UUID::toString).toList(),
                status
        );
    }

    private void markSent(String field) {
        sentFields.add(field);
    }

    private static String toStr(UUID uuid) {
        return uuid == null ? null : uuid.toString();
    }
}
