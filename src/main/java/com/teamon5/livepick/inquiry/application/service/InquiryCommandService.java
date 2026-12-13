package com.teamon5.livepick.inquiry.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.inquiry.application.dto.InquiryAnswerResult;
import com.teamon5.livepick.inquiry.application.dto.InquiryAnswerUpdateCommand;
import com.teamon5.livepick.inquiry.application.dto.InquiryCreateCommand;
import com.teamon5.livepick.inquiry.application.dto.InquiryCreateResult;
import com.teamon5.livepick.inquiry.application.dto.InquiryReplyCommand;
import com.teamon5.livepick.inquiry.application.dto.InquiryUpdateCommand;
import com.teamon5.livepick.inquiry.application.dto.InquiryUpdateResult;
import com.teamon5.livepick.inquiry.domain.enums.InquiryAnswerStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquiryAttachTarget;
import com.teamon5.livepick.inquiry.domain.enums.InquiryOutboxEventType;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquirySubtype;
import com.teamon5.livepick.inquiry.domain.model.Inquiry;
import com.teamon5.livepick.inquiry.domain.model.InquiryAttachment;
import com.teamon5.livepick.inquiry.domain.model.InquiryMedia;
import com.teamon5.livepick.inquiry.domain.model.InquiryOutbox;
import com.teamon5.livepick.inquiry.domain.repository.InquiryAttachmentRepository;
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

// 문의와 답변은 inquiries 한 테이블에서 함께 관리한다.
// - 문의(회원): DRAFT → WAITING → ANSWERED
// - 답변(판매자): 임시저장(answer draft, 같은 행) → 발행(ANSWERED)
// 첨부는 inquiry_attachments에서 대상(QUESTION / REPLY_DRAFT / REPLY)으로 구분한다.
@Service
@RequiredArgsConstructor
public class InquiryCommandService {

    private static final ZoneId INQUIRY_ZONE = ZoneId.of("Asia/Seoul");
    private static final String INQUIRY_NO_PREFIX = "INQ-";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final InquiryRepository inquiryRepository;
    private final InquiryMediaRepository inquiryMediaRepository;
    private final InquiryAttachmentRepository inquiryAttachmentRepository;
    private final InquiryOutboxRepository inquiryOutboxRepository;

    // 문의 등록. status=DRAFT면 임시저장(검사 완화), WAITING이면 발행(전체 검사).
    @Transactional
    public InquiryCreateResult create(InquiryCreateCommand command) {
        List<InquiryMedia> medias = resolveMedias(command.userUuid(), command.mediaUuids());
        InquiryAttachment.validate(InquiryAttachTarget.QUESTION, medias);

        Inquiry inquiry = newInquiry(command);
        Inquiry saved = inquiryRepository.save(inquiry);

        if (!medias.isEmpty()) {
            inquiryAttachmentRepository.saveAll(
                    InquiryAttachment.attach(saved.getId(), InquiryAttachTarget.QUESTION, medias));
        }
        return InquiryCreateResult.from(saved);
    }

    // 문의 수정: 작성자 본인, 답변 완료 전까지만. 보낸 필드만 바꾸고, attachmentMediaIds를 보내면 첨부 전체를 교체한다.
    // status를 보내면 마지막에 바꾼다 (DRAFT → WAITING은 발행이라 전체 검사를 받는다).
    @Transactional
    public InquiryUpdateResult update(InquiryUpdateCommand command) {
        Inquiry inquiry = findForUpdate(command.inquiryId());
        if (!inquiry.isWrittenBy(command.userUuid())) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_UPDATE_FORBIDDEN);
        }
        validateSentValuesNotNull(command);

        InquirySubtype subtype = command.isSent("type") ? command.subtype() : inquiry.getSubtype();
        String title = command.isSent("title") ? command.title() : inquiry.getTitle();
        String content = command.isSent("content") ? command.content() : inquiry.getContent();
        inquiry.update(subtype, title, content);

        updateReferences(inquiry, command);

        if (command.isSent("attachmentMediaIds")) {
            replaceAttachments(inquiry.getId(), InquiryAttachTarget.QUESTION, command.userUuid(), command.mediaUuids());
        }
        if (command.isSent("status")) {
            inquiry.changeStatus(command.status());
        }

        Inquiry saved = inquiryRepository.save(inquiry);
        inquiryOutboxRepository.save(InquiryOutbox.create(
                InquiryOutboxEventType.INQUIRY_UPDATED,
                saved,
                null,
                LocalDateTime.now(INQUIRY_ZONE)
        ));
        return InquiryUpdateResult.from(saved);
    }

    // 답변 등록/임시저장 (POST). status=DRAFT면 임시저장을 덮어쓰고, PUBLISHED면 발행한다.
    @Transactional
    public InquiryAnswerResult answer(InquiryReplyCommand command) {
        Inquiry inquiry = findForUpdate(command.inquiryId());
        validateVisibleToShop(inquiry, command.shopUuid());

        // 같은 파일을 다시 연결할 수 있도록 기존 임시저장 첨부를 먼저 떼어 낸다
        inquiryAttachmentRepository.deleteAllByInquiryIdAndAttachTarget(
                inquiry.getId(), InquiryAttachTarget.REPLY_DRAFT);
        List<InquiryMedia> medias = resolveMedias(command.userUuid(), command.mediaUuids());

        if (command.status() == InquiryAnswerStatus.DRAFT) {
            return saveAnswerDraft(inquiry, command.content(), command.notifyCustomer(), medias);
        }
        return publishAnswer(inquiry, command.userUuid(), command.content(), command.notifyCustomer(), medias);
    }

    // 답변 임시저장 수정 (PATCH). 보낸 필드만 바꾸고, status=PUBLISHED면 발행한다.
    @Transactional
    public InquiryAnswerResult updateAnswer(InquiryAnswerUpdateCommand command) {
        Inquiry inquiry = findForUpdate(command.inquiryId());
        validateVisibleToShop(inquiry, command.shopUuid());
        if (inquiry.isAnswered()) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_ALREADY_ANSWERED);
        }
        if (!inquiry.hasAnswerDraft()) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_ANSWER_DRAFT_NOT_FOUND);
        }

        String content = command.isSent("content") ? command.content() : inquiry.getAnswerDraftContent();
        boolean notifyCustomer = command.isSent("notifyCustomer")
                ? command.notifyCustomer()
                : inquiry.isAnswerDraftNotifyCustomer();

        List<InquiryMedia> medias;
        if (command.isSent("attachmentMediaIds")) {
            inquiryAttachmentRepository.deleteAllByInquiryIdAndAttachTarget(
                    inquiry.getId(), InquiryAttachTarget.REPLY_DRAFT);
            medias = resolveMedias(command.userUuid(), command.mediaUuids());
        } else {
            medias = mediasOf(inquiryAttachmentRepository.findAllByInquiryIdAndAttachTarget(
                    inquiry.getId(), InquiryAttachTarget.REPLY_DRAFT));
        }

        if (command.status() == InquiryAnswerStatus.PUBLISHED) {
            // 발행 시 임시저장 첨부는 답변 첨부로 옮긴다 (같은 파일이므로 먼저 떼어 낸다)
            inquiryAttachmentRepository.deleteAllByInquiryIdAndAttachTarget(
                    inquiry.getId(), InquiryAttachTarget.REPLY_DRAFT);
            return publishAnswer(inquiry, command.userUuid(), content, notifyCustomer, medias);
        }

        if (command.isSent("attachmentMediaIds")) {
            attachAll(inquiry.getId(), InquiryAttachTarget.REPLY_DRAFT, medias);
        }
        return saveAnswerDraft(inquiry, content, notifyCustomer, null);
    }

    // 답변 임시저장: 첨부 목록을 넘기지 않으면(null) 기존 첨부를 그대로 둔다
    private InquiryAnswerResult saveAnswerDraft(
            Inquiry inquiry,
            String content,
            boolean notifyCustomer,
            List<InquiryMedia> medias
    ) {
        inquiry.saveAnswerDraft(content, notifyCustomer, LocalDateTime.now(INQUIRY_ZONE));
        if (medias != null) {
            attachAll(inquiry.getId(), InquiryAttachTarget.REPLY_DRAFT, medias);
        }
        inquiryRepository.save(inquiry);
        return InquiryAnswerResult.draft(inquiry);
    }

    // 답변 발행: 상태 ANSWERED, 답변 첨부 연결, 임시저장 비우기, INQUIRY_ANSWERED 아웃박스를 한 트랜잭션으로 처리한다.
    private InquiryAnswerResult publishAnswer(
            Inquiry inquiry,
            String userUuid,
            String content,
            boolean notifyCustomer,
            List<InquiryMedia> medias
    ) {
        InquiryAttachment.validate(InquiryAttachTarget.REPLY, medias);

        LocalDateTime answeredAt = LocalDateTime.now(INQUIRY_ZONE);
        // 표시명 스냅샷은 인증 헤더에 없어서 지금은 비워 둔다 (명세 확인 필요)
        inquiry.reply(content, userUuid, null, notifyCustomer, answeredAt);
        Inquiry saved = inquiryRepository.save(inquiry);

        attachAll(saved.getId(), InquiryAttachTarget.REPLY, medias);
        inquiryOutboxRepository.save(InquiryOutbox.create(
                InquiryOutboxEventType.INQUIRY_ANSWERED,
                saved,
                String.format("{\"notifyCustomer\":%s}", notifyCustomer),
                answeredAt
        ));
        return InquiryAnswerResult.published(saved);
    }

    private Inquiry newInquiry(InquiryCreateCommand command) {
        if (command.status() == InquiryStatus.DRAFT) {
            return Inquiry.createDraft(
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
        }
        if (command.status() != InquiryStatus.WAITING) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, "등록할 수 없는 문의 상태");
        }
        return Inquiry.create(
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
    }

    private Inquiry findForUpdate(String inquiryId) {
        return inquiryRepository.findByPublicIdForUpdate(inquiryId)
                .orElseThrow(() -> new BusinessException(InquiryErrorCode.INQUIRY_NOT_FOUND));
    }

    // 연관 주문·상품: 보내지 않은 값은 그대로 둔다. 주문을 다른 주문으로 바꾸면 주문상품은 초기화하고 주문번호를 함께 받는다.
    private void updateReferences(Inquiry inquiry, InquiryUpdateCommand command) {
        String orderUuid = inquiry.getRelatedOrderUuid();
        String orderNo = inquiry.getRelatedOrderNo();
        String orderItemUuid = inquiry.getRelatedOrderItemUuid();
        String productUuid = inquiry.getRelatedProductUuid();

        if (command.isSent("orderId") && !Objects.equals(command.orderUuid(), orderUuid)) {
            orderUuid = command.orderUuid();
            orderNo = orderUuid == null ? null : command.orderNo();
            orderItemUuid = null;
        }
        if (command.isSent("orderItemId")) {
            orderItemUuid = command.orderItemUuid();
        }
        if (command.isSent("productId")) {
            productUuid = command.productUuid();
        }
        inquiry.changeReferences(orderUuid, orderNo, orderItemUuid, productUuid);
    }

    private void validateSentValuesNotNull(InquiryUpdateCommand command) {
        boolean nullType = command.isSent("type") && command.subtype() == null;
        boolean nullTitle = command.isSent("title") && command.title() == null;
        boolean nullContent = command.isSent("content") && command.content() == null;
        boolean nullStatus = command.isSent("status") && command.status() == null;
        if (nullType || nullTitle || nullContent || nullStatus) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, "수정 값이 비어 있습니다");
        }
    }

    // 판매자는 문의를 받은 쇼핑몰이어야 하고, 임시저장 문의는 볼 수 없다
    private void validateVisibleToShop(Inquiry inquiry, String shopUuid) {
        if (!inquiry.isReceivedBy(shopUuid)) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_ACCESS_DENIED);
        }
        if (!inquiry.isVisibleToShop()) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_NOT_FOUND);
        }
    }

    // 대상별 첨부를 지우고 새 목록으로 바꾼다. 삭제가 먼저 반영되어야 같은 파일을 다시 연결할 수 있다.
    private void replaceAttachments(
            Long inquiryId,
            InquiryAttachTarget target,
            String userUuid,
            List<String> mediaUuids
    ) {
        inquiryAttachmentRepository.deleteAllByInquiryIdAndAttachTarget(inquiryId, target);
        List<InquiryMedia> medias = resolveMedias(userUuid, mediaUuids);
        InquiryAttachment.validate(target, medias);
        attachAll(inquiryId, target, medias);
    }

    private void attachAll(Long inquiryId, InquiryAttachTarget target, List<InquiryMedia> medias) {
        if (medias.isEmpty()) {
            return;
        }
        inquiryAttachmentRepository.saveAll(InquiryAttachment.attach(inquiryId, target, medias));
    }

    private List<InquiryMedia> mediasOf(List<InquiryAttachment> attachments) {
        if (attachments.isEmpty()) {
            return List.of();
        }
        Map<Long, InquiryMedia> mediaById = inquiryMediaRepository
                .findAllByIdIn(attachments.stream().map(InquiryAttachment::getMediaId).toList()).stream()
                .collect(Collectors.toMap(InquiryMedia::getId, Function.identity()));
        return attachments.stream().map(attachment -> mediaById.get(attachment.getMediaId())).toList();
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
