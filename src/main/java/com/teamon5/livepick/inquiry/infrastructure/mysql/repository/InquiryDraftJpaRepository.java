package com.teamon5.livepick.inquiry.infrastructure.mysql.repository;

import com.teamon5.livepick.inquiry.domain.enums.InquiryDraftType;
import com.teamon5.livepick.inquiry.infrastructure.mysql.entity.InquiryDraftEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InquiryDraftJpaRepository extends JpaRepository<InquiryDraftEntity, Long> {

    Optional<InquiryDraftEntity> findByPublicId(String publicId);

    List<InquiryDraftEntity> findAllByUserUuidAndDraftTypeOrderByUpdatedAtDesc(
            String userUuid,
            InquiryDraftType draftType
    );

    Optional<InquiryDraftEntity> findByInquiryIdAndDraftType(Long inquiryId, InquiryDraftType draftType);
}
