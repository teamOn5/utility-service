package com.teamon5.livepick.inquiry.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.type.UserRole;
import com.teamon5.livepick.inquiry.application.client.InquiryMediaStorageClient;
import com.teamon5.livepick.inquiry.application.dto.MediaCompleteResult;
import com.teamon5.livepick.inquiry.application.dto.StoredObject;
import com.teamon5.livepick.inquiry.application.dto.UploadUrlCommand;
import com.teamon5.livepick.inquiry.application.dto.UploadUrlResult;
import com.teamon5.livepick.inquiry.domain.enums.InquiryMediaPurpose;
import com.teamon5.livepick.inquiry.domain.enums.InquiryMediaType;
import com.teamon5.livepick.inquiry.domain.model.InquiryMedia;
import com.teamon5.livepick.inquiry.domain.repository.InquiryMediaRepository;
import com.teamon5.livepick.inquiry.error.InquiryErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class InquiryMediaCommandService {

    private static final ZoneId INQUIRY_ZONE = ZoneId.of("Asia/Seoul");
    private static final Duration UPLOAD_VALIDITY = Duration.ofMinutes(InquiryMedia.UPLOAD_TICKET_MINUTES);
    private static final String OBJECT_KEY_PREFIX = "inquiries/";
    private static final Pattern EXTENSION = Pattern.compile("\\.[A-Za-z0-9]{1,10}$");

    private final InquiryMediaRepository inquiryMediaRepository;
    private final InquiryMediaStorageClient inquiryMediaStorageClient;

    // live-service POST /api/v1/media/upload-url과 같은 흐름: 검증 후 PENDING 저장, presigned PUT URL 발급
    @Transactional
    public UploadUrlResult issueUploadUrl(UploadUrlCommand command) {
        // 답변 첨부(INQUIRY_REPLY_ATTACHMENT)는 쇼핑몰 판매자만 발급받을 수 있다
        if (command.purpose() == InquiryMediaPurpose.INQUIRY_REPLY_ATTACHMENT
                && command.role() != UserRole.SELLER) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_REPLY_MEDIA_FORBIDDEN);
        }
        InquiryMediaType mediaType = resolveMediaType(command.contentType());
        String objectKey = OBJECT_KEY_PREFIX + UUID.randomUUID() + extensionOf(command.originalFileName());

        InquiryMedia saved = inquiryMediaRepository.save(InquiryMedia.issue(
                mediaType,
                command.purpose(),
                command.originalFileName(),
                objectKey,
                command.contentType(),
                command.fileSize(),
                command.userUuid(),
                LocalDateTime.now(INQUIRY_ZONE)
        ));
        String uploadUrl = inquiryMediaStorageClient.presignUpload(objectKey, command.contentType(), UPLOAD_VALIDITY);

        return new UploadUrlResult(
                saved.getUploadId(),
                uploadUrl,
                objectKey,
                UPLOAD_VALIDITY.toSeconds(),
                Map.of("Content-Type", command.contentType())
        );
    }

    // live-service POST /api/v1/media/{uploadId}/complete와 같은 흐름.
    // 발급받은 본인인지, 만료되지 않았는지, S3 객체가 발급 내용과 같은지 확인한다. 이미 완료됐으면 같은 결과를 반환한다.
    @Transactional
    public MediaCompleteResult complete(String userUuid, String uploadId) {
        InquiryMedia media = inquiryMediaRepository.findByUploadId(uploadId)
                .orElseThrow(() -> new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_NOT_FOUND));
        if (!Objects.equals(media.getUploaderUuid(), userUuid)) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_UPLOADER_MISMATCH);
        }
        if (media.isCompleted()) {
            return MediaCompleteResult.from(media);
        }

        LocalDateTime now = LocalDateTime.now(INQUIRY_ZONE);
        if (media.isExpired(now)) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_UPLOAD_EXPIRED);
        }
        verifyStoredObject(media);

        media.complete(userUuid, media.getObjectKey(), now);
        return MediaCompleteResult.from(inquiryMediaRepository.save(media));
    }

    // 클라이언트가 보낸 값은 믿지 않고, 발급 당시 저장한 크기와 형식을 기준으로 실제 객체를 확인한다
    private void verifyStoredObject(InquiryMedia media) {
        StoredObject object = inquiryMediaStorageClient.findObject(media.getObjectKey())
                .orElseThrow(() -> new BusinessException(InquiryErrorCode.INQUIRY_ATTACHMENT_NOT_UPLOADED));
        if (object.size() != media.fileSizeOrZero()
                || !Objects.equals(object.contentType(), media.getContentType())) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_OBJECT_MISMATCH);
        }
    }

    private InquiryMediaType resolveMediaType(String contentType) {
        for (InquiryMediaType mediaType : InquiryMediaType.values()) {
            if (mediaType.supports(contentType)) {
                return mediaType;
            }
        }
        throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_CONTENT_TYPE_NOT_ALLOWED);
    }

    private String extensionOf(String fileName) {
        if (fileName == null) {
            return "";
        }
        Matcher matcher = EXTENSION.matcher(fileName);
        return matcher.find() ? matcher.group().toLowerCase() : "";
    }
}
