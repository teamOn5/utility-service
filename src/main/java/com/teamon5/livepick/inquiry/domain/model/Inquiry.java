package com.teamon5.livepick.inquiry.domain.model;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquirySubtype;
import com.teamon5.livepick.inquiry.domain.enums.InquiryType;
import com.teamon5.livepick.inquiry.error.InquiryErrorCode;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

// 문의 상태(회원): DRAFT(임시저장) → WAITING(발행, 답변 대기) → ANSWERED(답변 완료)
// 답변 임시저장(판매자)은 같은 행에 둔다. 답변을 발행하면 임시저장은 비워진다.
@Getter
@Builder(access = AccessLevel.PUBLIC, builderMethodName = "restore")
public class Inquiry {

    public static final int TITLE_MAX_LENGTH = 50;
    public static final int CONTENT_MIN_LENGTH = 20;
    public static final int CONTENT_MAX_LENGTH = 2000;
    public static final int REPLY_CONTENT_MAX_LENGTH = 2000;

    private Long id;
    private String publicId;
    private String inquiryNo;
    private String userUuid;
    private InquiryType inquiryType;
    private String storeUuid;
    private InquirySubtype subtype;
    private String relatedOrderUuid;
    private String relatedOrderNo;
    private String relatedOrderItemUuid;
    private String relatedProductUuid;
    private String title;
    private String content;
    private InquiryStatus status;
    private String answerDraftContent;
    private boolean answerDraftNotifyCustomer;
    private LocalDateTime answerDraftUpdatedAt;
    private String replyContent;
    private String repliedByUserUuid;
    private String repliedByDisplayName;
    private boolean replyNotifyCustomer;
    private LocalDateTime repliedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 문의 등록(발행): 필수값과 길이를 모두 검사하고 WAITING으로 만든다
    public static Inquiry create(
            String inquiryNo,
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
        Inquiry inquiry = createDraft(
                inquiryNo, userUuid, inquiryType, storeUuid, subtype,
                relatedOrderUuid, relatedOrderNo, relatedOrderItemUuid, relatedProductUuid, title, content);
        inquiry.publish();
        return inquiry;
    }

    // 문의 임시저장: 수신 유형, 쇼핑몰, 주문 연동 규칙과 길이 상한만 검사한다. 나머지는 발행 시 검사한다.
    public static Inquiry createDraft(
            String inquiryNo,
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
        validateRecipient(inquiryType);
        validateStore(inquiryType, storeUuid);
        validateOrderReference(relatedOrderUuid, relatedOrderNo, relatedOrderItemUuid);
        validateMaxLength(title, TITLE_MAX_LENGTH, "문의 제목 길이 오류");
        validateMaxLength(content, CONTENT_MAX_LENGTH, "문의 본문 길이 오류");

        return Inquiry.restore()
                .publicId(UUID.randomUUID().toString())
                .inquiryNo(inquiryNo)
                .userUuid(userUuid)
                .inquiryType(inquiryType)
                .storeUuid(storeUuid)
                .subtype(subtype)
                .relatedOrderUuid(relatedOrderUuid)
                .relatedOrderNo(relatedOrderNo)
                .relatedOrderItemUuid(relatedOrderItemUuid)
                .relatedProductUuid(relatedProductUuid)
                .title(title)
                .content(content)
                .status(InquiryStatus.DRAFT)
                .answerDraftNotifyCustomer(false)
                .replyNotifyCustomer(false)
                .build();
    }

    // 임시저장 문의를 발행한다. 발행 시점에 문의 필수값과 길이를 모두 검사한다.
    public void publish() {
        if (status != InquiryStatus.DRAFT) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_ALREADY_PUBLISHED);
        }
        if (subtype == null) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, "문의 유형 누락");
        }
        validateTitle(title);
        validateContent(content);
        this.status = InquiryStatus.WAITING;
    }

    // 연관 주문·상품 변경 (null이면 해제). 답변이 완료되기 전까지만 가능하다.
    public void changeReferences(
            String orderUuid,
            String orderNo,
            String orderItemUuid,
            String productUuid
    ) {
        validateEditable();
        validateOrderReference(orderUuid, orderNo, orderItemUuid);

        this.relatedOrderUuid = orderUuid;
        this.relatedOrderNo = orderNo;
        this.relatedOrderItemUuid = orderItemUuid;
        this.relatedProductUuid = productUuid;
    }

    // 문의 내용 수정. 임시저장 중에는 길이 상한만, 발행된 문의는 등록과 같은 검사를 한다.
    public void update(InquirySubtype subtype, String title, String content) {
        validateEditable();
        if (status == InquiryStatus.DRAFT) {
            validateMaxLength(title, TITLE_MAX_LENGTH, "문의 제목 길이 오류");
            validateMaxLength(content, CONTENT_MAX_LENGTH, "문의 본문 길이 오류");
        } else {
            validateTitle(title);
            validateContent(content);
        }

        this.subtype = subtype;
        this.title = title;
        this.content = content;
    }

    // 상태 변경 요청. DRAFT → WAITING은 발행, WAITING → DRAFT는 허용하지 않는다.
    public void changeStatus(InquiryStatus target) {
        if (target == status) {
            return;
        }
        if (target == InquiryStatus.WAITING && status == InquiryStatus.DRAFT) {
            publish();
            return;
        }
        if (target == InquiryStatus.DRAFT && status == InquiryStatus.WAITING) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_INVALID_STATUS_CHANGE);
        }
        throw new BusinessException(CommonErrorCode.INVALID_INPUT, "변경할 수 없는 문의 상태");
    }

    // 답변 임시저장 (문의당 1개, 덮어쓰기). 답변 대기 중인 문의에만 가능하다.
    public void saveAnswerDraft(String content, boolean notifyCustomer, LocalDateTime savedAt) {
        validateAnswerable();
        validateMaxLength(content, REPLY_CONTENT_MAX_LENGTH, "답변 임시저장 본문 길이 오류");

        this.answerDraftContent = content == null ? "" : content;
        this.answerDraftNotifyCustomer = notifyCustomer;
        this.answerDraftUpdatedAt = savedAt;
    }

    // 답변 발행 (1회, 수정 불가). 발행하면 답변 임시저장은 비운다.
    public void reply(
            String replyContent,
            String repliedByUserUuid,
            String repliedByDisplayName,
            boolean replyNotifyCustomer,
            LocalDateTime repliedAt
    ) {
        validateAnswerable();
        validateReplyContent(replyContent);

        this.replyContent = replyContent;
        this.repliedByUserUuid = repliedByUserUuid;
        this.repliedByDisplayName = repliedByDisplayName;
        this.replyNotifyCustomer = replyNotifyCustomer;
        this.repliedAt = repliedAt;
        this.status = InquiryStatus.ANSWERED;
        clearAnswerDraft();
    }

    public boolean hasAnswerDraft() {
        return answerDraftUpdatedAt != null;
    }

    public boolean isWrittenBy(String userUuid) {
        return Objects.equals(this.userUuid, userUuid);
    }

    public boolean isReceivedBy(String storeUuid) {
        return inquiryType == InquiryType.SHOP && Objects.equals(this.storeUuid, storeUuid);
    }

    // 판매자에게 보이는 문의인지 (임시저장 문의는 작성자만 본다)
    public boolean isVisibleToShop() {
        return status != InquiryStatus.DRAFT;
    }

    public boolean isDraft() {
        return status == InquiryStatus.DRAFT;
    }

    public boolean isAnswered() {
        return status == InquiryStatus.ANSWERED;
    }

    public boolean hasRelatedOrder() {
        return relatedOrderUuid != null;
    }

    private void clearAnswerDraft() {
        this.answerDraftContent = null;
        this.answerDraftNotifyCustomer = false;
        this.answerDraftUpdatedAt = null;
    }

    // 답변이 완료되면 문의를 수정할 수 없다
    private void validateEditable() {
        if (isAnswered()) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_ALREADY_ANSWERED);
        }
    }

    // 답변은 발행된 문의에만 등록한다. 임시저장 문의는 판매자에게 없는 것으로 취급한다.
    private void validateAnswerable() {
        if (isDraft()) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_NOT_FOUND);
        }
        if (isAnswered()) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_ALREADY_ANSWERED);
        }
    }

    private static void validateRecipient(InquiryType inquiryType) {
        if (inquiryType == null) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, "문의 수신 유형 누락");
        }
    }

    private static void validateStore(InquiryType inquiryType, String storeUuid) {
        if (inquiryType == InquiryType.SHOP && storeUuid == null) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_STORE_REQUIRED);
        }
        if (inquiryType == InquiryType.SYSTEM && storeUuid != null) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_STORE_NOT_ALLOWED);
        }
    }

    // 주문 UUID와 주문번호는 함께 채우거나 함께 비우고, 주문 상품은 주문 연동 시에만 허용
    private static void validateOrderReference(
            String relatedOrderUuid,
            String relatedOrderNo,
            String relatedOrderItemUuid
    ) {
        boolean hasOrderUuid = relatedOrderUuid != null;
        boolean hasOrderNo = relatedOrderNo != null;

        if (hasOrderUuid != hasOrderNo) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_INVALID_ORDER_REFERENCE);
        }
        if (!hasOrderUuid && relatedOrderItemUuid != null) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_INVALID_ORDER_REFERENCE);
        }
    }

    private static void validateTitle(String title) {
        if (title == null || title.isBlank() || title.length() > TITLE_MAX_LENGTH) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, "문의 제목 길이 오류");
        }
    }

    private static void validateContent(String content) {
        if (content == null
                || content.length() < CONTENT_MIN_LENGTH
                || content.length() > CONTENT_MAX_LENGTH) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, "문의 본문 길이 오류");
        }
    }

    private static void validateReplyContent(String replyContent) {
        if (replyContent == null
                || replyContent.isBlank()
                || replyContent.length() > REPLY_CONTENT_MAX_LENGTH) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, "답변 본문 길이 오류");
        }
    }

    private static void validateMaxLength(String value, int maxLength, String detail) {
        if (value != null && value.length() > maxLength) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, detail);
        }
    }
}
