package com.teamon5.livepick.inquiry.infrastructure.mysql.repository;

import com.teamon5.livepick.inquiry.domain.enums.InquiryOutboxStatus;
import com.teamon5.livepick.inquiry.infrastructure.mysql.entity.InquiryOutboxEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InquiryOutboxJpaRepository extends JpaRepository<InquiryOutboxEntity, Long> {

    List<InquiryOutboxEntity> findAllByStatusOrderByOccurredAtAsc(InquiryOutboxStatus status, Pageable pageable);
}
