package com.teamon5.livepick.inquiry.domain.model;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.inquiry.domain.enums.InquiryAttachTarget;
import com.teamon5.livepick.inquiry.error.InquiryErrorCode;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
public class InquiryAttachment {

    public static final int MAX_COUNT = 5;
    public static final long MAX_TOTAL_SIZE = 100L * 1024 * 1024;

    private final Long inquiryId;
    private final Long mediaId;
    private final InquiryAttachTarget attachTarget;
    private final int sortOrder;

    private InquiryAttachment(Long inquiryId, Long mediaId, InquiryAttachTarget attachTarget, int sortOrder) {
        this.inquiryId = inquiryId;
        this.mediaId = mediaId;
        this.attachTarget = attachTarget;
        this.sortOrder = sortOrder;
    }

    public static InquiryAttachment restore(
            Long inquiryId,
            Long mediaId,
            InquiryAttachTarget attachTarget,
            int sortOrder
    ) {
        return new InquiryAttachment(inquiryId, mediaId, attachTarget, sortOrder);
    }

    // 문의/답변에 첨부 연결. 전달한 순서대로 sortOrder 0~4를 부여한다.
    public static List<InquiryAttachment> attach(
            Long inquiryId,
            InquiryAttachTarget attachTarget,
            List<InquiryMedia> medias
    ) {
        validate(attachTarget, medias);

        List<InquiryAttachment> attachments = new ArrayList<>();
        for (int sortOrder = 0; sortOrder < medias.size(); sortOrder++) {
            InquiryMedia media = medias.get(sortOrder);
            attachments.add(new InquiryAttachment(inquiryId, media.getId(), attachTarget, sortOrder));
        }
        return attachments;
    }

    // 문의 첨부와 임시저장 첨부가 같은 규칙을 쓴다
    public static void validate(InquiryAttachTarget attachTarget, List<InquiryMedia> medias) {
        if (medias.size() > MAX_COUNT) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_ATTACHMENT_COUNT_EXCEEDED);
        }

        long totalSize = 0L;
        Set<Long> mediaIds = new HashSet<>();

        for (InquiryMedia media : medias) {
            validateMedia(attachTarget, media);

            if (!mediaIds.add(media.getId())) {
                throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_ALREADY_ATTACHED);
            }
            totalSize += media.fileSizeOrZero();
        }

        if (totalSize > MAX_TOTAL_SIZE) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_ATTACHMENT_TOTAL_SIZE_EXCEEDED);
        }
    }

    private static void validateMedia(InquiryAttachTarget attachTarget, InquiryMedia media) {
        if (!media.isCompleted()) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_ATTACHMENT_NOT_UPLOADED);
        }
        if (media.getPurpose() != attachTarget.purpose()) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_ATTACHMENT_PURPOSE_MISMATCH);
        }
    }
}
