package com.teamon5.livepick.inquiry.infrastructure.repository;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquiryType;
import com.teamon5.livepick.inquiry.domain.model.Inquiry;
import com.teamon5.livepick.inquiry.domain.repository.InquiryRepository;
import com.teamon5.livepick.inquiry.error.InquiryErrorCode;
import com.teamon5.livepick.inquiry.infrastructure.mysql.entity.InquiryEntity;
import com.teamon5.livepick.inquiry.infrastructure.mysql.mapper.InquiryMapper;
import com.teamon5.livepick.inquiry.infrastructure.mysql.repository.InquiryJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InquiryRepositoryImpl implements InquiryRepository {

    private final InquiryJpaRepository inquiryJpaRepository;

    @Override
    @Transactional
    public Inquiry save(Inquiry inquiry) {
        if (inquiry.getId() == null) {
            return InquiryMapper.toDomain(inquiryJpaRepository.save(InquiryMapper.toEntity(inquiry)));
        }
        InquiryEntity entity = findEntityById(inquiry.getId());
        entity.applyDomain(inquiry);
        return InquiryMapper.toDomain(inquiryJpaRepository.save(entity));
    }

    @Override
    public Optional<Inquiry> findById(Long id) {
        return inquiryJpaRepository.findById(id).map(InquiryMapper::toDomain);
    }

    @Override
    public Optional<Inquiry> findByPublicId(String publicId) {
        return inquiryJpaRepository.findByPublicId(publicId).map(InquiryMapper::toDomain);
    }

    @Override
    @Transactional
    public Optional<Inquiry> findByPublicIdForUpdate(String publicId) {
        return inquiryJpaRepository.findByPublicIdForUpdate(publicId).map(InquiryMapper::toDomain);
    }

    @Override
    public Optional<String> findLatestInquiryNo(String inquiryNoPrefix) {
        return inquiryJpaRepository.findFirstByInquiryNoStartingWithOrderByInquiryNoDesc(inquiryNoPrefix)
                .map(InquiryEntity::getInquiryNo);
    }

    @Override
    public PageResult<Inquiry> findAllByUser(String userUuid, String relatedOrderNo, int page, int size) {
        Page<InquiryEntity> result = inquiryJpaRepository.findAllByUser(
                userUuid, relatedOrderNo, PageRequest.of(page, size));
        return toPageResult(result, page, size);
    }

    @Override
    public PageResult<Inquiry> findAllByStore(
            String storeUuid,
            InquiryStatus status,
            String relatedOrderNo,
            int page,
            int size
    ) {
        Page<InquiryEntity> result = inquiryJpaRepository.findAllByStore(
                storeUuid, status, relatedOrderNo, PageRequest.of(page, size));
        return toPageResult(result, page, size);
    }

    @Override
    public PageResult<Inquiry> findAllByType(InquiryType inquiryType, InquiryStatus status, int page, int size) {
        Page<InquiryEntity> result = inquiryJpaRepository.findAllByType(
                inquiryType, status, PageRequest.of(page, size));
        return toPageResult(result, page, size);
    }

    @Override
    public long countByUser(String userUuid, InquiryStatus status) {
        return inquiryJpaRepository.countByUserUuidAndInquiryStatus(userUuid, status);
    }

    @Override
    public long countByStore(String storeUuid, InquiryStatus status) {
        return inquiryJpaRepository.countByStoreUuidAndInquiryStatus(storeUuid, status);
    }

    @Override
    public PageResult<Inquiry> findAllAnsweredByStoreAndReplier(
            String storeUuid,
            String repliedByUserUuid,
            int page,
            int size
    ) {
        Page<InquiryEntity> result = inquiryJpaRepository.findAllByStoreAndReplier(
                storeUuid, InquiryStatus.ANSWERED, repliedByUserUuid, PageRequest.of(page, size));
        return toPageResult(result, page, size);
    }

    private InquiryEntity findEntityById(Long id) {
        return inquiryJpaRepository.findById(id)
                .orElseThrow(() -> new BusinessException(InquiryErrorCode.INQUIRY_NOT_FOUND));
    }

    private PageResult<Inquiry> toPageResult(Page<InquiryEntity> result, int page, int size) {
        List<Inquiry> content = result.getContent().stream()
                .map(InquiryMapper::toDomain)
                .toList();
        return PageResult.of(content, page, size, result.getTotalElements());
    }
}
