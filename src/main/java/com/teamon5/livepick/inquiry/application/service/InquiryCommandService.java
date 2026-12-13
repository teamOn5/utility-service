package com.teamon5.livepick.inquiry.application.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.inquiry.application.dto.InquiryCreateCommand;
import com.teamon5.livepick.inquiry.application.dto.InquiryCreateResult;
import com.teamon5.livepick.inquiry.domain.enums.InquiryAttachTarget;
import com.teamon5.livepick.inquiry.domain.model.Inquiry;
import com.teamon5.livepick.inquiry.domain.model.InquiryAttachment;
import com.teamon5.livepick.inquiry.domain.model.InquiryMedia;
import com.teamon5.livepick.inquiry.domain.repository.InquiryAttachmentRepository;
import com.teamon5.livepick.inquiry.domain.repository.InquiryMediaRepository;
import com.teamon5.livepick.inquiry.domain.repository.InquiryRepository;
import com.teamon5.livepick.inquiry.error.InquiryErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InquiryCommandService {

    private static final ZoneId INQUIRY_ZONE = ZoneId.of("Asia/Seoul");
    private static final String INQUIRY_NO_PREFIX = "INQ-";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final InquiryRepository inquiryRepository;
    private final InquiryMediaRepository inquiryMediaRepository;
    private final InquiryAttachmentRepository inquiryAttachmentRepository;

    @Transactional
    public InquiryCreateResult create(InquiryCreateCommand command) {
        List<InquiryMedia> medias = resolveMedias(command.userUuid(), command.mediaUuids());
        InquiryAttachment.validate(InquiryAttachTarget.QUESTION, medias);

        Inquiry inquiry = Inquiry.create(
                nextInquiryNo(),
                command.userUuid(),
                command.recipientType(),
                command.shopUuid(),
                command.subtype(),
                command.orderUuid(),
                command.orderNo(),
                command.orderItemUuid(),
                command.productUuid(),
                command.title(),
                command.content()
        );
        Inquiry saved = inquiryRepository.save(inquiry);

        if (!medias.isEmpty()) {
            inquiryAttachmentRepository.saveAll(
                    InquiryAttachment.attach(saved.getId(), InquiryAttachTarget.QUESTION, medias));
        }
        return InquiryCreateResult.from(saved);
    }

    // live-service의 업로드 완료 검증과 같은 기준: 발급자 본인, 중복 첨부 없음.
    // 업로드 완료 여부·용도·개수·용량은 InquiryAttachment.validate에서 확인한다.
    private List<InquiryMedia> resolveMedias(String userUuid, List<String> mediaUuids) {
        if (mediaUuids == null || mediaUuids.isEmpty()) {
            return List.of();
        }
        if (new HashSet<>(mediaUuids).size() != mediaUuids.size()) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_ALREADY_ATTACHED);
        }

        Map<String, InquiryMedia> mediaByUuid = inquiryMediaRepository.findAllByMediaUuidIn(mediaUuids).stream()
                .collect(Collectors.toMap(InquiryMedia::getMediaUuid, Function.identity()));

        List<InquiryMedia> medias = new ArrayList<>();
        for (String mediaUuid : mediaUuids) {
            InquiryMedia media = mediaByUuid.get(mediaUuid);
            if (media == null) {
                throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_NOT_FOUND);
            }
            if (!Objects.equals(media.getUploaderUuid(), userUuid)) {
                throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_UPLOADER_MISMATCH);
            }
            if (inquiryAttachmentRepository.existsByMediaId(media.getId())) {
                throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_ALREADY_ATTACHED);
            }
            medias.add(media);
        }
        return medias;
    }

    // 형식: INQ-yyyyMMdd-NNN (일자별 순번, 3자리)
    private String nextInquiryNo() {
        String prefix = INQUIRY_NO_PREFIX + LocalDate.now(INQUIRY_ZONE).format(DATE_FORMAT) + "-";
        int next = inquiryRepository.findLatestInquiryNo(prefix)
                .map(latest -> Integer.parseInt(latest.substring(prefix.length())) + 1)
                .orElse(1);
        return prefix + String.format("%03d", next);
    }
}
