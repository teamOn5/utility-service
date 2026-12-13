package com.teamon5.livepick.inquiry.application.dto;

import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquirySubtype;
import com.teamon5.livepick.inquiry.domain.enums.InquiryType;

import java.util.List;

public record InquiryCreateCommand(
        String userUuid,
        InquirySubtype subtype,
        InquiryType recipientType,
        String shopUuid,
        String orderUuid,
        String orderNo,
        String orderItemUuid,
        String productUuid,
        String title,
        String content,
        List<String> mediaUuids,
        InquiryStatus status
) {
}
