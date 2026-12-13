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
    private String replyContent;
    private String repliedByUserUuid;
    private String repliedByDisplayName;
    private boolean replyNotifyCustomer;
    private LocalDateTime repliedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 문의 등록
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
        validateRequiredType(inquiryType, subtype);
        validateStore(inquiryType, storeUuid);
        validateOrderReference(relatedOrderUuid, relatedOrderNo, relatedOrderItemUuid);
        validateTitle(title);
        validateContent(content);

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
                .status(InquiryStatus.WAITING)
                .replyNotifyCustomer(false)
                .build();
    }

    // 문의 수정 (답변 전까지만 가능)
    public void update(InquirySubtype subtype, String title, String content) {
        validateWaiting();
        validateTitle(title);
        validateContent(content);

        this.subtype = subtype;
        this.title = title;
        this.content = content;
    }

    // 답변 등록 (1회, 수정 불가)
    public void reply(
            String replyContent,
            String repliedByUserUuid,
            String repliedByDisplayName,
            boolean replyNotifyCustomer,
            LocalDateTime repliedAt
    ) {
        validateWaiting();
        validateReplyContent(replyContent);

        this.replyContent = replyContent;
        this.repliedByUserUuid = repliedByUserUuid;
        this.repliedByDisplayName = repliedByDisplayName;
        this.replyNotifyCustomer = replyNotifyCustomer;
        this.repliedAt = repliedAt;
        this.status = InquiryStatus.ANSWERED;
    }

    public boolean isWrittenBy(String userUuid) {
        return Objects.equals(this.userUuid, userUuid);
    }

    public boolean isReceivedBy(String storeUuid) {
        return inquiryType == InquiryType.SHOP && Objects.equals(this.storeUuid, storeUuid);
    }

    public boolean isAnswered() {
        return status == InquiryStatus.ANSWERED;
    }

    public boolean hasRelatedOrder() {
        return relatedOrderUuid != null;
    }

    private void validateWaiting() {
        if (isAnswered()) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_ALREADY_ANSWERED);
        }
    }

    // 임시저장에서 등록할 때 유형이 비어 있을 수 있다
    private static void validateRequiredType(InquiryType inquiryType, InquirySubtype subtype) {
        if (inquiryType == null || subtype == null) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, "문의 유형 누락");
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
}
