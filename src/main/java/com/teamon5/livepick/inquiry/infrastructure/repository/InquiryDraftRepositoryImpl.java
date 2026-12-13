package com.teamon5.livepick.inquiry.infrastructure.repository;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.inquiry.domain.enums.InquiryDraftType;
import com.teamon5.livepick.inquiry.domain.model.InquiryDraft;
import com.teamon5.livepick.inquiry.domain.repository.InquiryDraftRepository;
import com.teamon5.livepick.inquiry.error.InquiryErrorCode;
import com.teamon5.livepick.inquiry.infrastructure.mysql.entity.InquiryDraftEntity;
import com.teamon5.livepick.inquiry.infrastructure.mysql.mapper.InquiryDraftMapper;
import com.teamon5.livepick.inquiry.infrastructure.mysql.repository.InquiryDraftJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InquiryDraftRepositoryImpl implements InquiryDraftRepository {

    private final InquiryDraftJpaRepository inquiryDraftJpaRepository;

    @Override
    @Transactional
    public InquiryDraft save(InquiryDraft draft) {
        if (draft.getId() == null) {
            return InquiryDraftMapper.toDomain(
                    inquiryDraftJpaRepository.save(InquiryDraftMapper.toEntity(draft)));
        }
        InquiryDraftEntity entity = inquiryDraftJpaRepository.findById(draft.getId())
                .orElseThrow(() -> new BusinessException(InquiryErrorCode.INQUIRY_DRAFT_NOT_FOUND));
        entity.applyDomain(draft);
        return InquiryDraftMapper.toDomain(inquiryDraftJpaRepository.save(entity));
    }

    @Override
    public Optional<InquiryDraft> findByPublicId(String publicId) {
        return inquiryDraftJpaRepository.findByPublicId(publicId).map(InquiryDraftMapper::toDomain);
    }

    @Override
    public List<InquiryDraft> findAllQuestionDraftsByUserUuid(String userUuid) {
        return inquiryDraftJpaRepository
                .findAllByUserUuidAndDraftTypeOrderByUpdatedAtDesc(userUuid, InquiryDraftType.QUESTION)
                .stream()
                .map(InquiryDraftMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<InquiryDraft> findReplyDraftByInquiryId(Long inquiryId) {
        return inquiryDraftJpaRepository
                .findByInquiryIdAndDraftType(inquiryId, InquiryDraftType.REPLY)
                .map(InquiryDraftMapper::toDomain);
    }

    @Override
    @Transactional
    public void delete(InquiryDraft draft) {
        inquiryDraftJpaRepository.deleteById(draft.getId());
    }
}
