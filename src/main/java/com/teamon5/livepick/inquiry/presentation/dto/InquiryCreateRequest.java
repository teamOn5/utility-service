package com.teamon5.livepick.inquiry.presentation.dto;

import com.teamon5.livepick.inquiry.application.dto.InquiryCreateCommand;
import com.teamon5.livepick.inquiry.domain.enums.InquirySubtype;
import com.teamon5.livepick.inquiry.domain.enums.InquiryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record InquiryCreateRequest(
        @NotNull InquirySubtype type,
        @NotNull InquiryType recipientType,
        UUID shopId,
        UUID orderId,
        String orderNo,
        UUID orderItemId,
        UUID productId,
        @NotBlank String title,
        @NotBlank String content,
        List<UUID> attachmentMediaIds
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
                attachmentMediaIds == null ? List.of() : attachmentMediaIds.stream().map(UUID::toString).toList()
        );
    }

    private static String toStr(UUID uuid) {
        return uuid == null ? null : uuid.toString();
    }
}
