package com.teamon5.livepick.inquiry.domain.enums;

// 답변 등록 요청의 상태: 임시저장(DRAFT)은 문의 상태를 바꾸지 않고, 발행(PUBLISHED)은 답변을 확정한다
public enum InquiryAnswerStatus {
    DRAFT,
    PUBLISHED
}
