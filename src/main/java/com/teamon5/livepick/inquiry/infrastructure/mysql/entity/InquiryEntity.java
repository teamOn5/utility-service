package com.teamon5.livepick.inquiry.infrastructure.mysql.entity;

import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquirySubtype;
import com.teamon5.livepick.inquiry.domain.enums.InquiryType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.teamon5.livepick.inquiry.domain.model.Inquiry;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "inquiries",
        uniqueConstraints = {
                @UniqueConstraint(name = "UK_inquiries_public_id", columnNames = "public_id"),
                @UniqueConstraint(name = "UK_inquiries_inquiry_no", columnNames = "inquiry_no")
        },
        indexes = {
                @Index(name = "IDX_inquiries_user_created", columnList = "user_uuid, created_at DESC"),
                @Index(name = "IDX_inquiries_store_status_created", columnList = "store_uuid, status, created_at DESC"),
                @Index(name = "IDX_inquiries_type_status_created", columnList = "inquiry_type, status, created_at DESC"),
                @Index(name = "IDX_inquiries_store_order_no", columnList = "store_uuid, related_order_no"),
                @Index(name = "IDX_inquiries_user_order_no", columnList = "user_uuid, related_order_no")
        }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class InquiryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "public_id", nullable = false, updatable = false, columnDefinition = "CHAR(36)")
    private String publicId;

    @Column(name = "inquiry_no", nullable = false, updatable = false, length = 20)
    private String inquiryNo;

    @Column(name = "user_uuid", nullable = false, updatable = false, columnDefinition = "CHAR(36)")
    private String userUuid;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "inquiry_type", nullable = false, updatable = false, length = 16)
    private InquiryType inquiryType;

    @Column(name = "store_uuid", updatable = false, columnDefinition = "CHAR(36)")
    private String storeUuid;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "subtype", length = 20)
    private InquirySubtype subtype;

    @Column(name = "related_order_uuid", columnDefinition = "CHAR(36)")
    private String relatedOrderUuid;

    @Column(name = "related_order_no", length = 30)
    private String relatedOrderNo;

    @Column(name = "related_order_item_uuid", columnDefinition = "CHAR(36)")
    private String relatedOrderItemUuid;

    @Column(name = "related_product_uuid", columnDefinition = "CHAR(36)")
    private String relatedProductUuid;

    @Column(name = "title", length = 50)
    private String title;

    @Column(name = "content", length = 2000)
    private String content;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 16)
    private InquiryStatus status;

    @Column(name = "answer_draft_content", length = 2000)
    private String answerDraftContent;

    @Column(name = "answer_draft_notify_customer", nullable = false, columnDefinition = "TINYINT(1)")
    private boolean answerDraftNotifyCustomer;

    @Column(name = "answer_draft_updated_at", columnDefinition = "DATETIME(6)")
    private LocalDateTime answerDraftUpdatedAt;

    @Column(name = "reply_content", length = 2000)
    private String replyContent;

    @Column(name = "replied_by_user_uuid", columnDefinition = "CHAR(36)")
    private String repliedByUserUuid;

    @Column(name = "replied_by_display_name", length = 60)
    private String repliedByDisplayName;

    @Column(name = "reply_notify_customer", nullable = false, columnDefinition = "TINYINT(1)")
    private boolean replyNotifyCustomer;

    @Column(name = "replied_at", columnDefinition = "DATETIME(6)")
    private LocalDateTime repliedAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime updatedAt;

    // 변경 가능한 값만 반영한다 (id, 작성자, 수신 쇼핑몰은 불변)
    public void applyDomain(Inquiry inquiry) {
        this.subtype = inquiry.getSubtype();
        this.title = inquiry.getTitle();
        this.content = inquiry.getContent();
        this.relatedOrderUuid = inquiry.getRelatedOrderUuid();
        this.relatedOrderNo = inquiry.getRelatedOrderNo();
        this.relatedOrderItemUuid = inquiry.getRelatedOrderItemUuid();
        this.relatedProductUuid = inquiry.getRelatedProductUuid();
        this.status = inquiry.getStatus();
        this.answerDraftContent = inquiry.getAnswerDraftContent();
        this.answerDraftNotifyCustomer = inquiry.isAnswerDraftNotifyCustomer();
        this.answerDraftUpdatedAt = inquiry.getAnswerDraftUpdatedAt();
        this.replyContent = inquiry.getReplyContent();
        this.repliedByUserUuid = inquiry.getRepliedByUserUuid();
        this.repliedByDisplayName = inquiry.getRepliedByDisplayName();
        this.replyNotifyCustomer = inquiry.isReplyNotifyCustomer();
        this.repliedAt = inquiry.getRepliedAt();
    }
}
