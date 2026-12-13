package com.teamon5.livepick.inquiry.application.dto;

public record ShopAnswerSearchCondition(
        String shopId,
        String replierUuid,
        int page,
        int size
) {
}
