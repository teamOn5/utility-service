package com.teamon5.livepick.inquiry.domain.model;

import com.teamon5.livepick.inquiry.domain.enums.InquiryOutboxEventType;
import com.teamon5.livepick.inquiry.domain.enums.InquiryOutboxStatus;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder(access = AccessLevel.PUBLIC, builderMethodName = "restore")
public class InquiryOutbox {

    private Long id;
    private String eventId;
    private InquiryOutboxEventType eventType;
    private String inquiryUuid;
    private String storeUuid;
    private String userUuid;
    private String payload;
    private LocalDateTime occurredAt;
    private InquiryOutboxStatus status;

    public static InquiryOutbox create(
            InquiryOutboxEventType eventType,
            Inquiry inquiry,
            String payload,
            LocalDateTime occurredAt
    ) {
        return InquiryOutbox.restore()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .inquiryUuid(inquiry.getPublicId())
                .storeUuid(inquiry.getStoreUuid())
                .userUuid(inquiry.getUserUuid())
                .payload(payload)
                .occurredAt(occurredAt)
                .status(InquiryOutboxStatus.PENDING)
                .build();
    }

    public void markPublished() {
        this.status = InquiryOutboxStatus.PUBLISHED;
    }

    public void markFailed() {
        this.status = InquiryOutboxStatus.FAILED;
    }
}
