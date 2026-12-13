package com.teamon5.livepick.inquiry.application.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.inquiry.application.dto.InquiryAnswerResult;
import com.teamon5.livepick.inquiry.application.dto.InquiryCreateCommand;
import com.teamon5.livepick.inquiry.application.dto.InquiryCreateResult;
import com.teamon5.livepick.inquiry.application.dto.InquiryReplyCommand;
import com.teamon5.livepick.inquiry.domain.enums.InquiryAnswerStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquiryAttachTarget;
import com.teamon5.livepick.inquiry.domain.enums.InquiryOutboxEventType;
import com.teamon5.livepick.inquiry.domain.model.Inquiry;
import com.teamon5.livepick.inquiry.domain.model.InquiryAttachment;
import com.teamon5.livepick.inquiry.domain.model.InquiryDraft;
import com.teamon5.livepick.inquiry.domain.model.InquiryMedia;
import com.teamon5.livepick.inquiry.domain.model.InquiryOutbox;
import com.teamon5.livepick.inquiry.domain.repository.InquiryAttachmentRepository;
import com.teamon5.livepick.inquiry.domain.repository.InquiryDraftRepository;
import com.teamon5.livepick.inquiry.domain.repository.InquiryMediaRepository;
import com.teamon5.livepick.inquiry.domain.repository.InquiryOutboxRepository;
import com.teamon5.livepick.inquiry.domain.repository.InquiryRepository;
import com.teamon5.livepick.inquiry.error.InquiryErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
    private final InquiryDraftRepository inquiryDraftRepository;
    private final InquiryOutboxRepository inquiryOutboxRepository;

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

    // 답변 등록/임시저장을 같은 요청으로 처리한다 (블로그 글쓰기의 임시저장·발행과 같은 방식).
    // - DRAFT: 문의 상태는 그대로 두고 문의당 1개인 임시저장 답변을 덮어쓴다.
    // - PUBLISHED: 상태 ANSWERED, 답변 첨부 연결, 임시저장 삭제, INQUIRY_ANSWERED 아웃박스를 한 트랜잭션으로 처리한다.
    // 동시 등록은 행 잠금으로 막고, 이미 답변된 문의는 Inquiry.reply / InquiryDraft에서 409가 된다.
    @Transactional
    public InquiryAnswerResult answer(InquiryReplyCommand command) {
        Inquiry inquiry = inquiryRepository.findByPublicIdForUpdate(command.inquiryId())
                .orElseThrow(() -> new BusinessException(InquiryErrorCode.INQUIRY_NOT_FOUND));
        validateReceivedBy(inquiry, command.shopUuid());

        List<InquiryMedia> medias = resolveMedias(command.userUuid(), command.mediaUuids());
        if (command.status() == InquiryAnswerStatus.DRAFT) {
            return saveDraft(inquiry, command, medias);
        }
        return publish(inquiry, command, medias);
    }

    private InquiryAnswerResult saveDraft(Inquiry inquiry, InquiryReplyCommand command, List<InquiryMedia> medias) {
        InquiryDraft draft = inquiryDraftRepository.findReplyDraftByInquiryId(inquiry.getId())
                .map(existing -> {
                    existing.updateReply(inquiry, command.userUuid(), command.content(), command.notifyCustomer());
                    return existing;
                })
                .orElseGet(() -> InquiryDraft.createReply(
                        inquiry, command.userUuid(), command.content(), command.notifyCustomer()));
        draft.changeAttachments(medias);
        inquiryDraftRepository.save(draft);
        return InquiryAnswerResult.draft(inquiry);
    }

    private InquiryAnswerResult publish(Inquiry inquiry, InquiryReplyCommand command, List<InquiryMedia> medias) {
        InquiryAttachment.validate(InquiryAttachTarget.REPLY, medias);

        LocalDateTime answeredAt = LocalDateTime.now(INQUIRY_ZONE);
        // 표시명 스냅샷은 인증 헤더에 없어서 지금은 비워 둔다 (명세 확인 필요)
        inquiry.reply(command.content(), command.userUuid(), null, command.notifyCustomer(), answeredAt);
        Inquiry saved = inquiryRepository.save(inquiry);

        if (!medias.isEmpty()) {
            inquiryAttachmentRepository.saveAll(
                    InquiryAttachment.attach(saved.getId(), InquiryAttachTarget.REPLY, medias));
        }
        inquiryDraftRepository.findReplyDraftByInquiryId(saved.getId())
                .ifPresent(inquiryDraftRepository::delete);
        inquiryOutboxRepository.save(InquiryOutbox.create(
                InquiryOutboxEventType.INQUIRY_ANSWERED,
                saved,
                String.format("{\"notifyCustomer\":%s}", command.notifyCustomer()),
                answeredAt
        ));
        return InquiryAnswerResult.published(saved);
    }

    private void validateReceivedBy(Inquiry inquiry, String shopUuid) {
        if (!inquiry.isReceivedBy(shopUuid)) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_ACCESS_DENIED);
        }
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
