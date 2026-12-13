package com.teamon5.livepick.inquiry.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.core.page.PageConstants;
import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.inquiry.application.dto.InquiryDetailResult;
import com.teamon5.livepick.inquiry.application.dto.InquiryResult;
import com.teamon5.livepick.inquiry.application.dto.InquiryStatusCountResult;
import com.teamon5.livepick.inquiry.application.dto.MyInquirySearchCondition;
import com.teamon5.livepick.inquiry.application.dto.ShopAnswerSearchCondition;
import com.teamon5.livepick.inquiry.application.dto.ShopInquirySearchCondition;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.model.Inquiry;
import com.teamon5.livepick.inquiry.domain.repository.InquiryRepository;
import com.teamon5.livepick.inquiry.error.InquiryErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InquiryQueryService {

    private final InquiryRepository inquiryRepository;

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
