package com.teamon5.livepick.inquiry.infrastructure.mysql.entity;

import com.teamon5.livepick.inquiry.domain.enums.InquiryMediaPurpose;
import com.teamon5.livepick.inquiry.domain.enums.InquiryMediaStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquiryMediaType;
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

import com.teamon5.livepick.inquiry.domain.model.InquiryMedia;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "inquiry_media",
        uniqueConstraints = {
                @UniqueConstraint(name = "UK_inquiry_media_media_uuid", columnNames = "media_uuid"),
                @UniqueConstraint(name = "UK_inquiry_media_upload_id", columnNames = "upload_id")
        },
        indexes = {
                @Index(name = "IDX_inquiry_media_status_expires", columnList = "status, expires_at")
        }
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class InquiryMediaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "media_uuid", nullable = false, updatable = false, columnDefinition = "CHAR(36)")
    private String mediaUuid;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "media_type", nullable = false, length = 20)
    private InquiryMediaType mediaType;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "purpose", nullable = false, length = 30)
    private InquiryMediaPurpose purpose;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 20)
    private InquiryMediaStatus status;

    @Column(name = "full_path", length = 255)
    private String fullPath;

    @Column(name = "original_file_name", nullable = false, length = 255)
    private String originalFileName;

    @Column(name = "object_key", length = 255)
    private String objectKey;

    @Column(name = "content_type", length = 50)
    private String contentType;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "upload_id", columnDefinition = "CHAR(36)")
    private String uploadId;

    @Column(name = "uploader_uuid", columnDefinition = "CHAR(36)")
    private String uploaderUuid;

    @Column(name = "expires_at", columnDefinition = "DATETIME(6)")
    private LocalDateTime expiresAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime updatedAt;

    public void applyDomain(InquiryMedia media) {
        this.status = media.getStatus();
        this.fullPath = media.getFullPath();
    }
}
