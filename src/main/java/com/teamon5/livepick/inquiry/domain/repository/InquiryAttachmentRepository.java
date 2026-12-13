package com.teamon5.livepick.inquiry.domain.repository;

import com.teamon5.livepick.inquiry.domain.enums.InquiryAttachTarget;
import com.teamon5.livepick.inquiry.domain.model.InquiryAttachment;

import java.util.List;
import java.util.Optional;

public interface InquiryAttachmentRepository {

    List<InquiryAttachment> saveAll(List<InquiryAttachment> attachments);

    List<InquiryAttachment> findAllByInquiryId(Long inquiryId);

    boolean existsByMediaId(Long mediaId);

    Optional<InquiryAttachment> findByMediaId(Long mediaId);

    void deleteAllByInquiryIdAndAttachTarget(Long inquiryId, InquiryAttachTarget attachTarget);
}