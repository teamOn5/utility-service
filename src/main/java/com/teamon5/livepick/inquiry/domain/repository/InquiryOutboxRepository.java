package com.teamon5.livepick.inquiry.domain.repository;

import com.teamon5.livepick.inquiry.domain.enums.InquiryOutboxStatus;
import com.teamon5.livepick.inquiry.domain.model.InquiryOutbox;

import java.util.List;

public interface InquiryOutboxRepository {

    InquiryOutbox save(InquiryOutbox outbox);

    List<InquiryOutbox> findAllByStatus(InquiryOutboxStatus status, int limit);
}