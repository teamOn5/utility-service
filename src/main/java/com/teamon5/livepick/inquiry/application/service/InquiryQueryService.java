package com.teamon5.livepick.inquiry.application.service;

import com.msa.common.core.error.BusinessException;
import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.core.page.PageConstants;
import com.msa.common.core.page.PageResult;
import com.teamon5.livepick.inquiry.application.dto.InquiryResult;
import com.teamon5.livepick.inquiry.application.dto.MyInquirySearchCondition;
import com.teamon5.livepick.inquiry.domain.repository.InquiryRepository;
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

    private void validatePaging(int page, int size) {
        if (page < PageConstants.DEFAULT_PAGE) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, "page=" + page);
        }
        if (size < 1 || size > PageConstants.MAX_SIZE) {
            throw new BusinessException(CommonErrorCode.INVALID_INPUT, "size=" + size);
        }
    }
}
