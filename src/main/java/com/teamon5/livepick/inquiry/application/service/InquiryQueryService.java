package com.teamon5.livepick.inquiry.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.core.page.PageConstants;
import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.inquiry.application.dto.InquiryAnswerDraftResult;
import com.teamon5.livepick.inquiry.application.dto.InquiryDetailResult;
import com.teamon5.livepick.inquiry.application.dto.InquiryResult;
import com.teamon5.livepick.inquiry.application.dto.InquiryStatusCountResult;
import com.teamon5.livepick.inquiry.application.dto.MyInquirySearchCondition;
import com.teamon5.livepick.inquiry.application.dto.ShopAnswerSearchCondition;
import com.teamon5.livepick.inquiry.application.dto.ShopInquirySearchCondition;
import com.teamon5.livepick.inquiry.domain.enums.InquiryAttachTarget;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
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

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InquiryQueryService {

    private final InquiryRepository inquiryRepository;
    private final InquiryAttachmentRepository inquiryAttachmentRepository;
    private final InquiryMediaRepository inquiryMediaRepository;

    public PageResult<InquiryResult> findMyInquiries(MyInquirySearchCondition condition) {
        validatePaging(condition.page(), condition.size());
        return inquiryRepository.findAllByUser(
                        condition.userUuid(), condition.relatedOrderNo(), condition.page(), condition.size())
                .map(InquiryResult::from);
    }

    public InquiryDetailResult findMyInquiry(String userUuid, String inquiryId) {
        Inquiry inquiry = findByPublicId(inquiryId);
        if (!inquiry.isWrittenBy(userUuid)) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_ACCESS_DENIED);
        }
        return InquiryDetailResult.from(inquiry);
    }

    public InquiryStatusCountResult countMyInquiries(String userUuid) {
        return new InquiryStatusCountResult(
                inquiryRepository.countByUser(userUuid, InquiryStatus.WAITING),
                inquiryRepository.countByUser(userUuid, InquiryStatus.ANSWERED)
        );
    }

    public PageResult<InquiryResult> findShopInquiries(ShopInquirySearchCondition condition) {
        validatePaging(condition.page(), condition.size());
        return inquiryRepository.findAllByStore(
                        condition.shopId(), condition.status(), condition.relatedOrderNo(),
                        condition.page(), condition.size())
                .map(InquiryResult::from);
    }

    // 임시저장 문의는 작성자만 볼 수 있으므로 판매자에게는 없는 문의로 처리한다
    public InquiryDetailResult findShopInquiry(String inquiryId) {
        Inquiry inquiry = findByPublicId(inquiryId);
        if (!inquiry.isVisibleToShop()) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_NOT_FOUND);
        }
        return InquiryDetailResult.from(inquiry);
    }

    public InquiryStatusCountResult countShopInquiries(String shopId) {
        return new InquiryStatusCountResult(
                inquiryRepository.countByStore(shopId, InquiryStatus.WAITING),
                inquiryRepository.countByStore(shopId, InquiryStatus.ANSWERED)
        );
    }

    public PageResult<InquiryDetailResult> findShopAnswers(ShopAnswerSearchCondition condition) {
        validatePaging(condition.page(), condition.size());
        return inquiryRepository.findAllAnsweredByStoreAndReplier(
                        condition.shopId(), condition.replierUuid(), condition.page(), condition.size())
                .map(InquiryDetailResult::from);
    }

    // 판매자 상세 화면에서 답변 임시저장을 이어서 쓸 수 있도록 함께 조회한다.
    // 다른 쇼핑몰 문의이거나 임시저장이 없으면 비어 있게 돌려준다 (상세 조회 자체의 응답은 바꾸지 않는다).
    public Optional<InquiryAnswerDraftResult> findAnswerDraft(String shopUuid, String inquiryId) {
        Inquiry inquiry = findByPublicId(inquiryId);
        if (!inquiry.isReceivedBy(shopUuid) || !inquiry.hasAnswerDraft()) {
            return Optional.empty();
        }
        List<InquiryAttachment> attachments =
                inquiryAttachmentRepository.findAllByInquiryIdAndAttachTarget(inquiry.getId(), InquiryAttachTarget.REPLY_DRAFT);
        return Optional.of(InquiryAnswerDraftResult.of(inquiry, mediasOf(attachments)));
    }

    // 첨부 순서(sortOrder)를 유지해서 미디어를 돌려준다
    private List<InquiryMedia> mediasOf(List<InquiryAttachment> attachments) {
        if (attachments.isEmpty()) {
            return List.of();
        }
        Map<Long, InquiryMedia> mediaById = inquiryMediaRepository
                .findAllByIdIn(attachments.stream().map(InquiryAttachment::getMediaId).toList()).stream()
                .collect(Collectors.toMap(InquiryMedia::getId, Function.identity()));
        return attachments.stream().map(attachment -> mediaById.get(attachment.getMediaId())).toList();
    }

    private Inquiry findByPublicId(String inquiryId) {
        return inquiryRepository.findByPublicId(inquiryId)
                .orElseThrow(() -> new BusinessException(InquiryErrorCode.INQUIRY_NOT_FOUND));
    }

    private void validatePaging(int page, int size) {
        if (page < PageConstants.DEFAULT_PAGE) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, "page=" + page);
        }
        if (size < 1 || size > PageConstants.MAX_SIZE) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, "size=" + size);
        }
    }
}
