package com.teamon5.livepick.inquiry.infrastructure.mysql.repository;

import com.teamon5.livepick.inquiry.infrastructure.mysql.entity.InquiryMediaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InquiryMediaJpaRepository extends JpaRepository<InquiryMediaEntity, Long> {

    Optional<InquiryMediaEntity> findByMediaUuid(String mediaUuid);

    Optional<InquiryMediaEntity> findByUploadId(String uploadId);

    List<InquiryMediaEntity> findAllByMediaUuidIn(List<String> mediaUuids);

    List<InquiryMediaEntity> findAllByIdIn(List<Long> ids);
}
