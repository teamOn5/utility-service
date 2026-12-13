package com.teamon5.livepick.inquiry.infrastructure.mysql.entity;

import com.teamon5.livepick.inquiry.domain.enums.InquiryDraftType;
import com.teamon5.livepick.inquiry.domain.enums.InquirySubtype;
import com.teamon5.livepick.inquiry.domain.enums.InquiryType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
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

import com.teamon5.livepick.inquiry.domain.model.InquiryDraft;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "inquiry_drafts",
        uniqueConstraints = {
                @UniqueConstraint(name = "UK_inquiry_drafts_public_id", columnNames = "public_id"),
                @UniqueConstraint(name = "UK_inquiry_drafts_reply_inquiry", columnNames = "inquiry_id")
        },
        indexes = {
                @Index(name = "IDX_inquiry_drafts_user_type_updated", columnList = "user_uuid, draft_type, updated_at DESC")
        }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class InquiryDraftEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "public_id", nullable = false, updatable = false, columnDefinition = "CHAR(36)")
    private String publicId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "draft_type", nullable = false, updatable = false, length = 10)
    private InquiryDraftType draftType;

    @Column(name = "user_uuid", nullable = false, columnDefinition = "CHAR(36)")
    private String userUuid;

    @Column(name = "inquiry_id", updatable = false)
    private Long inquiryId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "inquiry_type", length = 16)
    private InquiryType inquiryType;

    @Column(name = "store_uuid", columnDefinition = "CHAR(36)")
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

    @Column(name = "reply_notify_customer", nullable = false, columnDefinition = "TINYINT(1)")
    private boolean replyNotifyCustomer;

    @Builder.Default
    @ElementCollection
    @CollectionTable(
            name = "inquiry_draft_attachments",
            joinColumns = @JoinColumn(name = "draft_id")
    )
    @OrderColumn(name = "sort_order")
    @Column(name = "media_id", nullable = false)
    private List<Long> mediaIds = new ArrayList<>();

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime updatedAt;

    // 임시저장 내용을 덮어쓴다 (draftType, publicId, 생성 시각은 불변)
    public void applyDomain(InquiryDraft draft) {
        this.userUuid = draft.getUserUuid();
        this.inquiryType = draft.getInquiryType();
        this.storeUuid = draft.getStoreUuid();
        this.subtype = draft.getSubtype();
        this.relatedOrderUuid = draft.getRelatedOrderUuid();
        this.relatedOrderNo = draft.getRelatedOrderNo();
        this.relatedOrderItemUuid = draft.getRelatedOrderItemUuid();
        this.relatedProductUuid = draft.getRelatedProductUuid();
        this.title = draft.getTitle();
        this.content = draft.getContent();
        this.replyNotifyCustomer = draft.isReplyNotifyCustomer();
        this.mediaIds.clear();
        this.mediaIds.addAll(draft.getMediaIds());
    }
}
