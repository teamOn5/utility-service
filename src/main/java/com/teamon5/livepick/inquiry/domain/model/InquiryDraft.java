package com.teamon5.livepick.inquiry.domain.model;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.inquiry.domain.enums.InquiryDraftType;
import com.teamon5.livepick.inquiry.domain.enums.InquirySubtype;
import com.teamon5.livepick.inquiry.domain.enums.InquiryType;
import com.teamon5.livepick.inquiry.error.InquiryErrorCode;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

// 임시저장은 형식 검증(길이)만 하고, 필수값·참조 규칙은 등록 시점에 Inquiry에서 검증한다
@Getter
@Builder(access = AccessLevel.PUBLIC, builderMethodName = "restore")
public class InquiryDraft {

    private Long id;
    private String publicId;
    private InquiryDraftType draftType;
    private String userUuid;
    private Long inquiryId;
    private InquiryType inquiryType;
    private String storeUuid;
    private InquirySubtype subtype;
    private String relatedOrderUuid;
    private String relatedOrderNo;
    private String relatedOrderItemUuid;
    private String relatedProductUuid;
    private String title;
    private String content;
    private boolean replyNotifyCustomer;
    @Builder.Default
    private List<Long> mediaIds = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 문의 임시저장
    public static InquiryDraft createQuestion(
            String userUuid,
            InquiryType inquiryType,
            String storeUuid,
            InquirySubtype subtype,
            String relatedOrderUuid,
            String relatedOrderNo,
            String relatedOrderItemUuid,
            String relatedProductUuid,
            String title,
            String content
    ) {
        InquiryDraft draft = InquiryDraft.restore()
                .publicId(UUID.randomUUID().toString())
                .draftType(InquiryDraftType.QUESTION)
                .userUuid(userUuid)
                .replyNotifyCustomer(false)
                .build();

        draft.updateQuestion(
                inquiryType,
                storeUuid,
                subtype,
                relatedOrderUuid,
                relatedOrderNo,
                relatedOrderItemUuid,
                relatedProductUuid,
                title,
                content
        );
        return draft;
    }

    public void updateQuestion(
            InquiryType inquiryType,
            String storeUuid,
            InquirySubtype subtype,
            String relatedOrderUuid,
            String relatedOrderNo,
            String relatedOrderItemUuid,
            String relatedProductUuid,
            String title,
            String content
    ) {
        validateType(InquiryDraftType.QUESTION);
        validateLength(title, Inquiry.TITLE_MAX_LENGTH, "임시저장 제목 길이 오류");
        validateLength(content, Inquiry.CONTENT_MAX_LENGTH, "임시저장 본문 길이 오류");

        this.inquiryType = inquiryType;
        this.storeUuid = storeUuid;
        this.subtype = subtype;
        this.relatedOrderUuid = relatedOrderUuid;
        this.relatedOrderNo = relatedOrderNo;
        this.relatedOrderItemUuid = relatedOrderItemUuid;
        this.relatedProductUuid = relatedProductUuid;
        this.title = title;
        this.content = content;
    }

    // 답변 임시저장 (문의당 1개, 마지막 저장자를 userUuid에 기록)
    public static InquiryDraft createReply(
            Inquiry inquiry,
            String writerUuid,
            String content,
            boolean replyNotifyCustomer
    ) {
        InquiryDraft draft = InquiryDraft.restore()
                .publicId(UUID.randomUUID().toString())
                .draftType(InquiryDraftType.REPLY)
                .inquiryId(inquiry.getId())
                .build();

        draft.updateReply(inquiry, writerUuid, content, replyNotifyCustomer);
        return draft;
    }

    public void updateReply(Inquiry inquiry, String writerUuid, String content, boolean replyNotifyCustomer) {
        validateType(InquiryDraftType.REPLY);
        validateReplyTarget(inquiry);
        validateLength(content, Inquiry.REPLY_CONTENT_MAX_LENGTH, "답변 임시저장 본문 길이 오류");

        this.userUuid = writerUuid;
        this.content = content;
        this.replyNotifyCustomer = replyNotifyCustomer;
    }

    public void changeAttachments(List<InquiryMedia> medias) {
        InquiryAttachment.validate(draftType.attachTarget(), medias);

        this.mediaIds = new ArrayList<>(medias.stream()
                .map(InquiryMedia::getId)
                .toList());
    }

    // 임시저장한 문의를 등록한다. 첨부는 저장된 문의 id로 InquiryAttachment.attach 해야 한다.
    public Inquiry submitQuestion(String inquiryNo) {
        validateType(InquiryDraftType.QUESTION);

        return Inquiry.create(
                inquiryNo,
                userUuid,
                inquiryType,
                storeUuid,
                subtype,
                relatedOrderUuid,
                relatedOrderNo,
                relatedOrderItemUuid,
                relatedProductUuid,
                title,
                content
        );
    }

    // 임시저장한 답변을 등록한다
    public void submitReply(
            Inquiry inquiry,
            String repliedByUserUuid,
            String repliedByDisplayName,
            LocalDateTime repliedAt
    ) {
        validateType(InquiryDraftType.REPLY);
        validateReplyTarget(inquiry);

        inquiry.reply(content, repliedByUserUuid, repliedByDisplayName, replyNotifyCustomer, repliedAt);
    }

    public List<Long> getMediaIds() {
        return List.copyOf(mediaIds);
    }

    public boolean isWrittenBy(String userUuid) {
        return Objects.equals(this.userUuid, userUuid);
    }

    public boolean isQuestion() {
        return draftType == InquiryDraftType.QUESTION;
    }

    public boolean isReply() {
        return draftType == InquiryDraftType.REPLY;
    }

    // 다른 유형의 임시저장 id로 접근하면 없는 것으로 처리한다
    public void validateType(InquiryDraftType expectedType) {
        if (draftType != expectedType) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_DRAFT_NOT_FOUND);
        }
    }

    private void validateReplyTarget(Inquiry inquiry) {
        if (!Objects.equals(inquiryId, inquiry.getId())) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_DRAFT_NOT_FOUND);
        }
        if (inquiry.isAnswered()) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_ALREADY_ANSWERED);
        }
    }

    private static void validateLength(String value, int maxLength, String detail) {
        if (value != null && value.length() > maxLength) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, detail);
        }
    }
}
