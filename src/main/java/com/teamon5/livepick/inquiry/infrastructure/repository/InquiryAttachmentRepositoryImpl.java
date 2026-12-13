package com.teamon5.livepick.inquiry.infrastructure.repository;

import com.teamon5.livepick.inquiry.domain.enums.InquiryAttachTarget;
import com.teamon5.livepick.inquiry.domain.model.InquiryAttachment;
import com.teamon5.livepick.inquiry.domain.model.InquiryAttachment;
import com.teamon5.livepick.inquiry.domain.repository.InquiryAttachmentRepository;
import com.teamon5.livepick.inquiry.infrastructure.mysql.entity.InquiryAttachmentEntity;
import com.teamon5.livepick.inquiry.infrastructure.mysql.mapper.InquiryAttachmentMapper;
import com.teamon5.livepick.inquiry.infrastructure.mysql.repository.InquiryAttachmentJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InquiryAttachmentRepositoryImpl implements InquiryAttachmentRepository {

    private final InquiryAttachmentJpaRepository inquiryAttachmentJpaRepository;

    @Override
    @Transactional
    public List<InquiryAttachment> saveAll(List<InquiryAttachment> attachments) {
        List<InquiryAttachmentEntity> entities = attachments.stream()
                .map(InquiryAttachmentMapper::toEntity)
                .toList();
        return inquiryAttachmentJpaRepository.saveAll(entities).stream()
                .map(InquiryAttachmentMapper::toDomain)
                .toList();
    }

    @Override
    public List<InquiryAttachment> findAllByInquiryId(Long inquiryId) {
        return inquiryAttachmentJpaRepository.findAllByInquiryId(inquiryId).stream()
                .map(InquiryAttachmentMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByMediaId(Long mediaId) {
        return inquiryAttachmentJpaRepository.existsByMediaId(mediaId);
    }

    @Override
    public Optional<InquiryAttachment> findByMediaId(Long mediaId) {
        return inquiryAttachmentJpaRepository.findByMediaId(mediaId).map(InquiryAttachmentMapper::toDomain);
    }

    @Override
    @Transactional
    public void deleteAllByInquiryIdAndAttachTarget(Long inquiryId, InquiryAttachTarget attachTarget) {
        inquiryAttachmentJpaRepository.deleteAllByInquiryIdAndAttachTarget(inquiryId, attachTarget);
    }
}
