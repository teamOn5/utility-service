package com.teamon5.livepick.inquiry.infrastructure.mysql.entity;

import com.teamon5.livepick.inquiry.domain.enums.InquiryAttachTarget;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(
        name = "inquiry_attachments",
        uniqueConstraints = {
                @UniqueConstraint(name = "UK_inquiry_attachments_media", columnNames = "media_id"),
                @UniqueConstraint(
                        name = "UK_inquiry_attachments_order",
                        columnNames = {"inquiry_id", "attach_target", "sort_order"}
                )
        }
)
@IdClass(InquiryAttachmentId.class)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class InquiryAttachmentEntity {

    @Id
    @Column(name = "inquiry_id", nullable = false, updatable = false)
    private Long inquiryId;

    @Id
    @Column(name = "media_id", nullable = false, updatable = false)
    private Long mediaId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "attach_target", nullable = false, length = 10)
    private InquiryAttachTarget attachTarget;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;
}
