package com.teamon5.livepick.inquiry.domain.enums;

public enum InquiryAttachTarget {
    QUESTION(InquiryMediaPurpose.INQUIRY_ATTACHMENT),
    REPLY_DRAFT(InquiryMediaPurpose.INQUIRY_REPLY_ATTACHMENT),
    REPLY(InquiryMediaPurpose.INQUIRY_REPLY_ATTACHMENT);

    private final InquiryMediaPurpose purpose;

    InquiryAttachTarget(InquiryMediaPurpose purpose) {
        this.purpose = purpose;
    }

    public InquiryMediaPurpose purpose() {
        return purpose;
    }
}
