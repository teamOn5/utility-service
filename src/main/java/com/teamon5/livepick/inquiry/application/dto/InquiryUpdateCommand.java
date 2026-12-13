package com.teamon5.livepick.inquiry.application.dto;

import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquirySubtype;

import java.util.List;
import java.util.Set;

// sentFields: 요청 본문에 실제로 보낸 필드 이름. 보내지 않은 필드는 바꾸지 않는다 (null과 구분해야 연동 해제를 표현할 수 있다)
public record InquiryUpdateCommand(
        String userUuid,
        String inquiryId,
        Set<String> sentFields,
        InquirySubtype subtype,
        String orderUuid,
        String orderNo,
        String orderItemUuid,
        String productUuid,
        String title,
        String content,
        List<String> mediaUuids,
        InquiryStatus status
) {

    public boolean isSent(String field) {
        return sentFields.contains(field);
    }
}
