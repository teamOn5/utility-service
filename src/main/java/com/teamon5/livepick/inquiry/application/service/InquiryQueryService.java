package com.teamon5.livepick.inquiry.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.core.page.PageConstants;
import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.inquiry.application.dto.InquiryDetailResult;
import com.teamon5.livepick.inquiry.application.dto.InquiryReplyDraftResult;
import com.teamon5.livepick.inquiry.application.dto.InquiryResult;
import com.teamon5.livepick.inquiry.application.dto.InquiryStatusCountResult;
import com.teamon5.livepick.inquiry.application.dto.MyInquirySearchCondition;
import com.teamon5.livepick.inquiry.application.dto.ShopAnswerSearchCondition;
import com.teamon5.livepick.inquiry.application.dto.ShopInquirySearchCondition;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.model.Inquiry;
import com.teamon5.livepick.inquiry.domain.model.InquiryMedia;
import com.teamon5.livepick.inquiry.domain.repository.InquiryDraftRepository;
import com.teamon5.livepick.inquiry.domain.repository.InquiryMediaRepository;
import com.teamon5.livepick.inquiry.domain.repository.InquiryRepository;
import com.teamon5.livepick.inquiry.error.InquiryErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InquiryQueryService {

    private final InquiryRepository inquiryRepository;
    private final InquiryDraftRepository inquiryDraftRepository;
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

    public InquiryDetailResult findShopInquiry(String inquiryId) {
        return InquiryDetailResult.from(findByPublicId(inquiryId));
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

    // 판매자 상세 화면에서 임시저장 답변을 이어서 쓸 수 있도록 함께 조회한다.
    // 임시저장은 문의를 받은 쇼핑몰에만 보여 주며, 다른 쇼핑몰이면 비어 있게 돌려준다 (상세 조회 자체의 응답은 바꾸지 않는다).
    public Optional<InquiryReplyDraftResult> findReplyDraft(String shopUuid, String inquiryId) {
        Inquiry inquiry = findByPublicId(inquiryId);
        if (!inquiry.isReceivedBy(shopUuid)) {
            return Optional.empty();
        }
        return inquiryDraftRepository.findReplyDraftByInquiryId(inquiry.getId())
                .map(draft -> InquiryReplyDraftResult.of(draft, mediaUuidsOf(draft.getMediaIds())));
    }

    // 임시저장은 내부 id로 보관하므로, 저장된 순서대로 mediaId(UUID)를 돌려준다
    private List<String> mediaUuidsOf(List<Long> mediaIds) {
        if (mediaIds.isEmpty()) {
            return List.of();
        }
        Map<Long, String> uuidById = inquiryMediaRepository.findAllByIdIn(mediaIds).stream()
                .collect(Collectors.toMap(InquiryMedia::getId, InquiryMedia::getMediaUuid));
        return mediaIds.stream().map(uuidById::get).toList();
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
