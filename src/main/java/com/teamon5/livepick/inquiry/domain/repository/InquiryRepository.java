package com.teamon5.livepick.inquiry.domain.repository;

import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquiryType;
import com.teamon5.livepick.inquiry.domain.model.Inquiry;

import java.util.Optional;

public interface InquiryRepository {

    Inquiry save(Inquiry inquiry);

    Optional<Inquiry> findById(Long id);

    Optional<Inquiry> findByPublicId(String publicId);

    // 답변 등록처럼 동시에 상태를 바꾸면 안 되는 경우 행 잠금으로 조회한다
    Optional<Inquiry> findByPublicIdForUpdate(String publicId);

    Optional<String> findLatestInquiryNo(String inquiryNoPrefix);

    PageResult<Inquiry> findAllByUser(String userUuid, String relatedOrderNo, int page, int size);

    PageResult<Inquiry> findAllByStore(
            String storeUuid,
            InquiryStatus status,
            String relatedOrderNo,
            int page,
            int size
    );

    PageResult<Inquiry> findAllByType(InquiryType inquiryType, InquiryStatus status, int page, int size);

    long countByUser(String userUuid, InquiryStatus status);

    long countByStore(String storeUuid, InquiryStatus status);

    PageResult<Inquiry> findAllAnsweredByStoreAndReplier(String storeUuid, String repliedByUserUuid, int page, int size);
}