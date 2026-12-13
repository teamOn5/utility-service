package com.teamon5.livepick.inquiry.presentation.dto;

import com.teamon5.livepick.inquiry.application.dto.InquiryStatusCountResult;

public record InquiryStatusCountResponse(long waiting, long answered) {

    public static InquiryStatusCountResponse from(InquiryStatusCountResult result) {
        return new InquiryStatusCountResponse(result.waiting(), result.answered());
    }
}
