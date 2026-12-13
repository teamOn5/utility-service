-- inquiry-service DDL (MySQL 8.0, InnoDB, utf8mb4)
-- 1:1 문의 (DRAFT → WAITING → ANSWERED) / 답변 임시저장 (같은 행, 발행 시 확정) / presigned URL 첨부 / 이벤트 아웃박스

CREATE TABLE `inquiries` (
  `id`                         BIGINT        NOT NULL AUTO_INCREMENT,
  `public_id`                  CHAR(36)      NOT NULL COMMENT 'API 노출용 UUID (inquiryId)',
  `inquiry_no`                 VARCHAR(20)   NOT NULL COMMENT '문의번호 INQ-yyyyMMdd-NNN',
  `user_uuid`                  CHAR(36)      NOT NULL COMMENT '작성자 계정 UUID (논리 참조)',
  `inquiry_type`               VARCHAR(16)   NOT NULL COMMENT 'SHOP(입점 쇼핑몰) / SYSTEM(LIVE PICK 고객센터)',
  `store_uuid`                 CHAR(36)      NULL     COMMENT '수신 쇼핑몰 UUID · SHOP이면 필수, SYSTEM이면 NULL',
  `subtype`                    VARCHAR(20)   NULL     COMMENT 'ORDER / DELIVERY / PAYMENT / CANCEL_RETURN / PRODUCT / LIVE / SHORTFORM / USER / ETC · DRAFT는 NULL 허용',
  `related_order_uuid`         CHAR(36)      NULL     COMMENT '연동 주문 UUID · 주문 관련 문의가 아니면 NULL',
  `related_order_no`           VARCHAR(30)   NULL     COMMENT '연동 주문번호 스냅샷 (ORD-8492048) · 주문 연동 시 주문 서비스 값으로 저장, 검색용',
  `related_order_item_uuid`    CHAR(36)      NULL     COMMENT '연동 주문 상품 UUID · 주문 연동 시에만',
  `related_product_uuid`       CHAR(36)      NULL     COMMENT '연관 상품 UUID · 상품 관련이 아니면 NULL (주문 상품 선택 시 그 상품)',
  `title`                      VARCHAR(50)   NULL     COMMENT '제목 · DRAFT는 NULL 허용',
  `content`                    VARCHAR(2000) NULL     COMMENT '문의 본문 · DRAFT는 NULL 허용',
  `status`                     VARCHAR(16)   NOT NULL DEFAULT 'WAITING' COMMENT '문의 상태 (회원): DRAFT(임시저장) / WAITING(발행, 답변 대기) / ANSWERED(답변 완료)',
  `published_at`               DATETIME(6)   NULL     COMMENT '문의 발행 시각 (DRAFT → WAITING) · 임시저장이면 NULL',
  `reply_status`               VARCHAR(16)   NULL     COMMENT '답변 상태 (판매자): DRAFT(임시저장) / PUBLISHED(발행) · 답변 없으면 NULL',
  `reply_content`              VARCHAR(2000) NULL     COMMENT '답변 본문 · 임시저장과 발행이 같이 쓴다 (발행 후 수정 불가)',
  `replied_by_user_uuid`       CHAR(36)      NULL     COMMENT '답변한 쇼핑몰 오너/직원 또는 관리자',
  `replied_by_display_name`    VARCHAR(60)   NULL     COMMENT '답변 시점 표시명 스냅샷',
  `reply_notify_customer`      TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '답변 발행 시 알림톡/SMS 발송 여부',
  `replied_at`                 DATETIME(6)   NULL     COMMENT '답변 발행 시각',
  `created_at`                 DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at`                 DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_inquiries_public_id` (`public_id`),
  UNIQUE KEY `UK_inquiries_inquiry_no` (`inquiry_no`),
  KEY `IDX_inquiries_user_status_created` (`user_uuid`, `status`, `created_at` DESC),
  KEY `IDX_inquiries_store_status_created` (`store_uuid`, `status`, `created_at` DESC),
  KEY `IDX_inquiries_type_status_created` (`inquiry_type`, `status`, `created_at` DESC),
  KEY `IDX_inquiries_store_order_no` (`store_uuid`, `related_order_no`),
  KEY `IDX_inquiries_user_order_no` (`user_uuid`, `related_order_no`),
  CONSTRAINT `CK_inquiries_type`    CHECK (`inquiry_type` IN ('SHOP', 'SYSTEM')),
  CONSTRAINT `CK_inquiries_store`   CHECK ((`inquiry_type` = 'SHOP' AND `store_uuid` IS NOT NULL)
                                        OR (`inquiry_type` = 'SYSTEM' AND `store_uuid` IS NULL)),
  CONSTRAINT `CK_inquiries_order`   CHECK ((`related_order_uuid` IS NULL AND `related_order_no` IS NULL AND `related_order_item_uuid` IS NULL)
                                        OR (`related_order_uuid` IS NOT NULL AND `related_order_no` IS NOT NULL)),
  CONSTRAINT `CK_inquiries_status`  CHECK (`status` IN ('DRAFT', 'WAITING', 'ANSWERED')),
  CONSTRAINT `CK_inquiries_published` CHECK ((`status` = 'DRAFT' AND `published_at` IS NULL)
                                          OR (`status` <> 'DRAFT' AND `published_at` IS NOT NULL)),
  -- 임시저장이 아니면 문의 필드는 모두 채워져 있어야 한다 (발행 시 검증)
  CONSTRAINT `CK_inquiries_fields`  CHECK (`status` = 'DRAFT'
                                        OR (`subtype` IS NOT NULL AND `title` IS NOT NULL AND `content` IS NOT NULL)),
  -- 답변 상태는 문의 상태와 맞아야 한다: 임시저장은 WAITING에서만, 발행은 ANSWERED에서만
  CONSTRAINT `CK_inquiries_reply_status` CHECK (`reply_status` IS NULL
                                        OR (`reply_status` = 'DRAFT' AND `status` = 'WAITING')
                                        OR (`reply_status` = 'PUBLISHED' AND `status` = 'ANSWERED')),
  -- 답변 본문은 임시저장·발행 모두 있어야 하고, 발행 시각은 발행 후에만 있다
  CONSTRAINT `CK_inquiries_reply`   CHECK ((`reply_status` IS NULL AND `reply_content` IS NULL AND `replied_at` IS NULL)
                                        OR (`reply_status` = 'DRAFT' AND `reply_content` IS NOT NULL AND `replied_at` IS NULL)
                                        OR (`reply_status` = 'PUBLISHED' AND `reply_content` IS NOT NULL AND `replied_at` IS NOT NULL))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '1:1 문의 + 답변 (문의 상태: 임시저장→발행→답변 완료, 답변 상태: 임시저장→발행)';

CREATE TABLE `inquiry_media` (
  `id`                  BIGINT        NOT NULL AUTO_INCREMENT,
  `media_uuid`          CHAR(36)      NOT NULL COMMENT 'API 노출용 mediaId',
  `media_type`          VARCHAR(20)   NOT NULL COMMENT 'IMAGE / DOCUMENT(PDF)',
  `purpose`             VARCHAR(30)   NOT NULL COMMENT 'INQUIRY_ATTACHMENT / INQUIRY_REPLY_ATTACHMENT',
  `status`              VARCHAR(20)   NOT NULL COMMENT 'PENDING / COMPLETED',
  `full_path`           VARCHAR(255)  NULL     COMMENT '업로드 완료 후 접근 경로',
  `original_file_name`  VARCHAR(255)  NOT NULL COMMENT '사용자가 올린 원본 파일명',
  `object_key`          VARCHAR(255)  NULL     COMMENT 'S3 object key (inquiries/{uuid}.{ext})',
  `content_type`        VARCHAR(50)   NULL,
  `file_size`           BIGINT        NULL     COMMENT 'bytes',
  `upload_id`           CHAR(36)      NULL     COMMENT '업로드 티켓 ID',
  `uploader_uuid`       CHAR(36)      NULL     COMMENT '티켓 발급 대상 (complete 시 본인 확인)',
  `expires_at`          DATETIME(6)   NULL     COMMENT '티켓 만료 시각 (발급 + 5분)',
  `created_at`          DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at`          DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_inquiry_media_media_uuid` (`media_uuid`),
  UNIQUE KEY `UK_inquiry_media_upload_id` (`upload_id`),
  KEY `IDX_inquiry_media_status_expires` (`status`, `expires_at`) COMMENT '만료된 PENDING 정리 배치용',
  CONSTRAINT `CK_inquiry_media_type`    CHECK (`media_type` IN ('IMAGE', 'DOCUMENT')),
  CONSTRAINT `CK_inquiry_media_purpose` CHECK (`purpose` IN ('INQUIRY_ATTACHMENT', 'INQUIRY_REPLY_ATTACHMENT')),
  CONSTRAINT `CK_inquiry_media_status`  CHECK (`status` IN ('PENDING', 'COMPLETED'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '문의/답변 첨부 미디어 (presigned URL 업로드)';

-- 문의 첨부 (QUESTION) · 답변 임시저장 첨부 (REPLY_DRAFT) · 발행된 답변 첨부 (REPLY)
-- 답변 발행 시 REPLY_DRAFT 행을 REPLY로 바꾼다. 문의 임시저장 첨부는 QUESTION으로 둔다.
CREATE TABLE `inquiry_attachments` (
  `inquiry_id`     BIGINT       NOT NULL,
  `media_id`       BIGINT       NOT NULL,
  `attach_target`  VARCHAR(12)  NOT NULL COMMENT 'QUESTION / REPLY_DRAFT / REPLY',
  `sort_order`     INT          NOT NULL COMMENT '0~4',
  PRIMARY KEY (`inquiry_id`, `media_id`),
  UNIQUE KEY `UK_inquiry_attachments_media` (`media_id`) COMMENT '한 파일은 한 곳에만 연결',
  UNIQUE KEY `UK_inquiry_attachments_order` (`inquiry_id`, `attach_target`, `sort_order`),
  CONSTRAINT `FK_inquiry_attachments_inquiry` FOREIGN KEY (`inquiry_id`) REFERENCES `inquiries` (`id`),
  CONSTRAINT `FK_inquiry_attachments_media`   FOREIGN KEY (`media_id`)   REFERENCES `inquiry_media` (`id`),
  CONSTRAINT `CK_inquiry_attachments_target`  CHECK (`attach_target` IN ('QUESTION', 'REPLY_DRAFT', 'REPLY')),
  CONSTRAINT `CK_inquiry_attachments_sort`    CHECK (`sort_order` BETWEEN 0 AND 4)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '문의/답변 첨부 연결 (대상별 최대 5개)';

CREATE TABLE `inquiry_outbox` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT,
  `event_id`      CHAR(36)     NOT NULL,
  `event_type`    VARCHAR(30)  NOT NULL COMMENT 'INQUIRY_CREATED / INQUIRY_UPDATED / INQUIRY_ANSWERED',
  `inquiry_uuid`  CHAR(36)     NOT NULL,
  `store_uuid`    CHAR(36)     NULL,
  `user_uuid`     CHAR(36)     NOT NULL COMMENT '문의 작성자 (답변 알림 수신자)',
  `payload`       TEXT         NULL,
  `occurred_at`   DATETIME(6)  NOT NULL,
  `status`        VARCHAR(20)  NOT NULL COMMENT 'live-service outbox 상태값과 동일',
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_inquiry_outbox_event_id` (`event_id`),
  KEY `IDX_inquiry_outbox_status_occurred` (`status`, `occurred_at`) COMMENT '릴레이 폴링용'
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '문의 도메인 이벤트 아웃박스';
