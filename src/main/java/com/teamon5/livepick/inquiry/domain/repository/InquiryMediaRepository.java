package com.teamon5.livepick.inquiry.domain.repository;

import com.teamon5.livepick.inquiry.domain.model.InquiryMedia;

import java.util.List;
import java.util.Optional;

public interface InquiryMediaRepository {

    InquiryMedia save(InquiryMedia media);

    Optional<InquiryMedia> findByMediaUuid(String mediaUuid);

    Optional<InquiryMedia> findByUploadId(String uploadId);

    List<InquiryMedia> findAllByMediaUuidIn(List<String> mediaUuids);

    List<InquiryMedia> findAllByIdIn(List<Long> ids);
}