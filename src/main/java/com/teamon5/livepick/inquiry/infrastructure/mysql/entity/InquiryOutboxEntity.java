package com.teamon5.livepick.inquiry.infrastructure.mysql.entity;

import com.teamon5.livepick.inquiry.domain.enums.InquiryOutboxEventType;
import com.teamon5.livepick.inquiry.domain.enums.InquiryOutboxStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

import com.teamon5.livepick.inquiry.domain.model.InquiryOutbox;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "inquiry_outbox",
        uniqueConstraints = {
                @UniqueConstraint(name = "UK_inquiry_outbox_event_id", columnNames = "event_id")
        },
        indexes = {
                @Index(name = "IDX_inquiry_outbox_status_occurred", columnList = "status, occurred_at")
        }
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class InquiryOutboxEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "event_id", nullable = false, updatable = false, columnDefinition = "CHAR(36)")
    private String eventId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "event_type", nullable = false, updatable = false, length = 30)
    private InquiryOutboxEventType eventType;

    @Column(name = "inquiry_uuid", nullable = false, updatable = false, columnDefinition = "CHAR(36)")
    private String inquiryUuid;

    @Column(name = "store_uuid", updatable = false, columnDefinition = "CHAR(36)")
    private String storeUuid;

    @Column(name = "user_uuid", nullable = false, updatable = false, columnDefinition = "CHAR(36)")
    private String userUuid;

    @Column(name = "payload", columnDefinition = "TEXT")
    private String payload;

    @Column(name = "occurred_at", nullable = false, updatable = false, columnDefinition = "DATETIME(6)")
    private LocalDateTime occurredAt;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 20)
    private InquiryOutboxStatus status;

    public void applyDomain(InquiryOutbox outbox) {
        this.status = outbox.getStatus();
    }
}
