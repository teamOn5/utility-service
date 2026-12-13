package com.teamon5.livepick.inquiry.infrastructure.mysql.repository;

import com.teamon5.livepick.inquiry.domain.enums.InquiryAttachTarget;
import com.teamon5.livepick.inquiry.infrastructure.mysql.entity.InquiryAttachmentEntity;
import com.teamon5.livepick.inquiry.infrastructure.mysql.entity.InquiryAttachmentId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InquiryAttachmentJpaRepository extends JpaRepository<InquiryAttachmentEntity, InquiryAttachmentId> {

    List<InquiryAttachmentEntity> findAllByInquiryId(Long inquiryId);

    boolean existsByMediaId(Long mediaId);

    Optional<InquiryAttachmentEntity> findByMediaId(Long mediaId);

    List<InquiryAttachmentEntity> findAllByInquiryIdAndAttachTargetOrderBySortOrderAsc(
            Long inquiryId, InquiryAttachTarget attachTarget);

    void deleteAllByInquiryIdAndAttachTarget(Long inquiryId, InquiryAttachTarget attachTarget);
}
