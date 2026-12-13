package com.teamon5.livepick.inquiry.application.dto;

import com.teamon5.livepick.inquiry.domain.model.InquiryDraft;

import java.time.LocalDateTime;
import java.util.List;

// 문의 상세 조회에 함께 내려주는 임시저장 답변
public record InquiryReplyDraftResult(
        String content,
        List<String> mediaUuids,
        boolean notifyCustomer,
        LocalDateTime updatedAt
) {

    public static InquiryReplyDraftResult of(InquiryDraft draft, List<String> mediaUuids) {
        return new InquiryReplyDraftResult(
                draft.getContent(),
                List.copyOf(mediaUuids),
                draft.isReplyNotifyCustomer(),
                draft.getUpdatedAt()
        );
    }
}
