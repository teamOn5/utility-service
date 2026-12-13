package com.teamon5.livepick.inquiry.domain.enums;

public enum InquiryDraftType {
    QUESTION(InquiryAttachTarget.QUESTION),
    REPLY(InquiryAttachTarget.REPLY);

    private final InquiryAttachTarget attachTarget;

    InquiryDraftType(InquiryAttachTarget attachTarget) {
        this.attachTarget = attachTarget;
    }

    public InquiryAttachTarget attachTarget() {
        return attachTarget;
    }
}
