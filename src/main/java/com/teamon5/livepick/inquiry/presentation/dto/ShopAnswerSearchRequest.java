package com.teamon5.livepick.inquiry.presentation.dto;

import com.msa.common.core.page.PageConstants;
import com.teamon5.livepick.inquiry.application.dto.ShopAnswerSearchCondition;

public record ShopAnswerSearchRequest(
        Integer page,
        Integer size
) {

    public ShopAnswerSearchCondition toCondition(String shopId, String replierUuid) {
        return new ShopAnswerSearchCondition(
                shopId,
                replierUuid,
                page == null ? PageConstants.DEFAULT_PAGE : page,
                size == null ? PageConstants.DEFAULT_SIZE : size
        );
    }
}
