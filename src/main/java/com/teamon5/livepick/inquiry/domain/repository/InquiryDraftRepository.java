package com.teamon5.livepick.inquiry.domain.repository;

import com.teamon5.livepick.inquiry.domain.model.InquiryDraft;

import java.util.List;
import java.util.Optional;

public interface InquiryDraftRepository {

    InquiryDraft save(InquiryDraft draft);

    Optional<InquiryDraft> findByPublicId(String publicId);

    List<InquiryDraft> findAllQuestionDraftsByUserUuid(String userUuid);

    Optional<InquiryDraft> findReplyDraftByInquiryId(Long inquiryId);

    void delete(InquiryDraft draft);
}