package com.teamon5.livepick.inquiry.infrastructure.repository;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.inquiry.domain.model.InquiryMedia;
import com.teamon5.livepick.inquiry.domain.repository.InquiryMediaRepository;
import com.teamon5.livepick.inquiry.error.InquiryErrorCode;
import com.teamon5.livepick.inquiry.infrastructure.mysql.entity.InquiryMediaEntity;
import com.teamon5.livepick.inquiry.infrastructure.mysql.mapper.InquiryMediaMapper;
import com.teamon5.livepick.inquiry.infrastructure.mysql.repository.InquiryMediaJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InquiryMediaRepositoryImpl implements InquiryMediaRepository {

    private final InquiryMediaJpaRepository inquiryMediaJpaRepository;

    @Override
    @Transactional
    public InquiryMedia save(InquiryMedia media) {
        if (media.getId() == null) {
            return InquiryMediaMapper.toDomain(
                    inquiryMediaJpaRepository.save(InquiryMediaMapper.toEntity(media)));
        }
        InquiryMediaEntity entity = inquiryMediaJpaRepository.findById(media.getId())
                .orElseThrow(() -> new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_NOT_FOUND));
        entity.applyDomain(media);
        return InquiryMediaMapper.toDomain(inquiryMediaJpaRepository.save(entity));
    }

    @Override
    public Optional<InquiryMedia> findByMediaUuid(String mediaUuid) {
        return inquiryMediaJpaRepository.findByMediaUuid(mediaUuid).map(InquiryMediaMapper::toDomain);
    }

    @Override
    public Optional<InquiryMedia> findByUploadId(String uploadId) {
        return inquiryMediaJpaRepository.findByUploadId(uploadId).map(InquiryMediaMapper::toDomain);
    }

    @Override
    public List<InquiryMedia> findAllByMediaUuidIn(List<String> mediaUuids) {
        return inquiryMediaJpaRepository.findAllByMediaUuidIn(mediaUuids).stream()
                .map(InquiryMediaMapper::toDomain)
                .toList();
    }

    @Override
    public List<InquiryMedia> findAllByIdIn(List<Long> ids) {
        return inquiryMediaJpaRepository.findAllByIdIn(ids).stream()
                .map(InquiryMediaMapper::toDomain)
                .toList();
    }
}
