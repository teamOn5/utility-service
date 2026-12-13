package com.teamon5.livepick.inquiry.presentation.dto;

import com.teamon5.livepick.inquiry.application.dto.InquiryCreateCommand;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquirySubtype;
import com.teamon5.livepick.inquiry.domain.enums.InquiryType;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

// status를 생략하면 발행(WAITING). DRAFT는 임시저장이라 유형·제목·본문을 비워도 된다 (발행 시 도메인이 검사한다).
public record InquiryCreateRequest(
        InquirySubtype type,
        @NotNull InquiryType recipientType,
        UUID shopId,
        UUID orderId,
        String orderNo,
        UUID orderItemId,
        UUID productId,
        String title,
        String content,
        List<UUID> attachmentMediaIds,
        InquiryStatus status
) {

    public InquiryCreateCommand toCommand(String userUuid) {
        return new InquiryCreateCommand(
                userUuid,
                type,
                recipientType,
                toStr(shopId),
                toStr(orderId),
                orderNo,
                toStr(orderItemId),
                toStr(productId),
                title,
                content,
                attachmentMediaIds == null ? List.of() : attachmentMediaIds.stream().map(UUID::toString).toList(),
                status == null ? InquiryStatus.WAITING : status
        );
    }

    private static String toStr(UUID uuid) {
        return uuid == null ? null : uuid.toString();
    }
}
