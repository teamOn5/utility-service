package com.teamon5.livepick.inquiry.application.service;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.inquiry.application.client.InquiryMediaStorageClient;
import com.teamon5.livepick.inquiry.domain.enums.InquiryAttachTarget;
import com.teamon5.livepick.inquiry.domain.model.Inquiry;
import com.teamon5.livepick.inquiry.domain.model.InquiryAttachment;
import com.teamon5.livepick.inquiry.domain.model.InquiryMedia;
import com.teamon5.livepick.inquiry.domain.repository.InquiryAttachmentRepository;
import com.teamon5.livepick.inquiry.domain.repository.InquiryMediaRepository;
import com.teamon5.livepick.inquiry.domain.repository.InquiryRepository;
import com.teamon5.livepick.inquiry.error.InquiryErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InquiryMediaQueryService {

    // 다운로드 URL은 짧게만 유효하다
    private static final Duration DOWNLOAD_VALIDITY = Duration.ofMinutes(5);

    private final InquiryMediaRepository inquiryMediaRepository;
    private final InquiryAttachmentRepository inquiryAttachmentRepository;
    private final InquiryRepository inquiryRepository;
    private final InquiryMediaStorageClient inquiryMediaStorageClient;

    // 열람 권한: 연결 전이면 업로드한 본인, 연결 후이면 문의 작성자.
    // 쇼핑몰 관리자 열람은 판매자 소속을 확인할 방법이 정해진 뒤 추가한다 (현재는 거부).
    public String findDownloadUrl(String userUuid, String mediaUuid) {
        InquiryMedia media = inquiryMediaRepository.findByMediaUuid(mediaUuid)
                .filter(InquiryMedia::isCompleted)
                .orElseThrow(() -> new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_NOT_FOUND));

        validateAccess(media, userUuid);
        return inquiryMediaStorageClient.presignDownload(media.getObjectKey(), DOWNLOAD_VALIDITY);
    }

    private void validateAccess(InquiryMedia media, String userUuid) {
        Optional<InquiryAttachment> attachment = inquiryAttachmentRepository.findByMediaId(media.getId());
        // 연결 전이거나 답변 임시저장 첨부이면 업로드한 본인만 연다 (임시저장은 작성자에게 보이지 않는다)
        if (attachment.isEmpty() || attachment.get().getAttachTarget() == InquiryAttachTarget.REPLY_DRAFT) {
            if (!Objects.equals(media.getUploaderUuid(), userUuid)) {
                throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_ACCESS_DENIED);
            }
            return;
        }

        Inquiry inquiry = inquiryRepository.findById(attachment.get().getInquiryId())
                .orElseThrow(() -> new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_NOT_FOUND));
        if (!inquiry.isWrittenBy(userUuid)) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_ACCESS_DENIED);
        }
    }
}
