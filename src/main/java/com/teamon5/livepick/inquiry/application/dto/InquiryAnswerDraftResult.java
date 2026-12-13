package com.teamon5.livepick.inquiry.application.dto;

import com.teamon5.livepick.inquiry.domain.model.Inquiry;
import com.teamon5.livepick.inquiry.domain.model.InquiryMedia;

import java.time.LocalDateTime;
import java.util.List;

// 판매자 상세 조회에 함께 내려주는 답변 임시저장 (replyStatus=DRAFT인 답변)
public record InquiryAnswerDraftResult(
        String content,
        List<String> mediaUuids,
        boolean notifyCustomer,
        LocalDateTime updatedAt
) {

    public static InquiryAnswerDraftResult of(Inquiry inquiry, List<InquiryMedia> medias) {
        return new InquiryAnswerDraftResult(
                inquiry.getReplyContent(),
                medias.stream().map(InquiryMedia::getMediaUuid).toList(),
                inquiry.isReplyNotifyCustomer(),
                inquiry.getUpdatedAt()
        );
    }
}
