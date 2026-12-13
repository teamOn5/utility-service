package com.teamon5.livepick.inquiry.infrastructure.mysql.mapper;

import com.teamon5.livepick.inquiry.domain.model.InquiryOutbox;
import com.teamon5.livepick.inquiry.infrastructure.mysql.entity.InquiryOutboxEntity;

public final class InquiryOutboxMapper {

    private InquiryOutboxMapper() {
    }

    public static InquiryOutboxEntity toEntity(InquiryOutbox outbox) {
        return InquiryOutboxEntity.builder()
                .eventId(outbox.getEventId())
                .eventType(outbox.getEventType())
                .inquiryUuid(outbox.getInquiryUuid())
                .storeUuid(outbox.getStoreUuid())
                .userUuid(outbox.getUserUuid())
                .payload(outbox.getPayload())
                .occurredAt(outbox.getOccurredAt())
                .status(outbox.getStatus())
                .build();
    }

    public static InquiryOutbox toDomain(InquiryOutboxEntity entity) {
        return InquiryOutbox.restore()
                .id(entity.getId())
                .eventId(entity.getEventId())
                .eventType(entity.getEventType())
                .inquiryUuid(entity.getInquiryUuid())
                .storeUuid(entity.getStoreUuid())
                .userUuid(entity.getUserUuid())
                .payload(entity.getPayload())
                .occurredAt(entity.getOccurredAt())
                .status(entity.getStatus())
                .build();
    }
}
