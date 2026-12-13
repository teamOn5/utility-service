package com.teamon5.livepick.inquiry.infrastructure.repository;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.inquiry.domain.enums.InquiryOutboxStatus;
import com.teamon5.livepick.inquiry.domain.model.InquiryOutbox;
import com.teamon5.livepick.inquiry.domain.repository.InquiryOutboxRepository;
import com.teamon5.livepick.inquiry.error.InquiryErrorCode;
import com.teamon5.livepick.inquiry.infrastructure.mysql.entity.InquiryOutboxEntity;
import com.teamon5.livepick.inquiry.infrastructure.mysql.mapper.InquiryOutboxMapper;
import com.teamon5.livepick.inquiry.infrastructure.mysql.repository.InquiryOutboxJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InquiryOutboxRepositoryImpl implements InquiryOutboxRepository {

    private final InquiryOutboxJpaRepository inquiryOutboxJpaRepository;

    @Override
    @Transactional
    public InquiryOutbox save(InquiryOutbox outbox) {
        if (outbox.getId() == null) {
            return InquiryOutboxMapper.toDomain(
                    inquiryOutboxJpaRepository.save(InquiryOutboxMapper.toEntity(outbox)));
        }
        InquiryOutboxEntity entity = inquiryOutboxJpaRepository.findById(outbox.getId())
                .orElseThrow(() -> new BusinessException(InquiryErrorCode.INQUIRY_NOT_FOUND));
        entity.applyDomain(outbox);
        return InquiryOutboxMapper.toDomain(inquiryOutboxJpaRepository.save(entity));
    }

    @Override
    public List<InquiryOutbox> findAllByStatus(InquiryOutboxStatus status, int limit) {
        return inquiryOutboxJpaRepository
                .findAllByStatusOrderByOccurredAtAsc(status, PageRequest.of(0, limit))
                .stream()
                .map(InquiryOutboxMapper::toDomain)
                .toList();
    }
}
