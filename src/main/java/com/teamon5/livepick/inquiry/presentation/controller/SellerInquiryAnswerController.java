package com.teamon5.livepick.inquiry.presentation.controller;

import com.msa.common.auth.AuthUser;
import com.msa.common.auth.CurrentUser;
import com.msa.common.auth.RequireRole;
import com.msa.common.core.page.PageResult;
import com.msa.common.core.type.UserRole;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.inquiry.application.service.InquiryQueryService;
import com.teamon5.livepick.inquiry.presentation.dto.InquiryDetailResponse;
import com.teamon5.livepick.inquiry.presentation.dto.ShopAnswerSearchRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/seller/shops/{shopId}/inquiry-answers")
@RequiredArgsConstructor
@RequireRole(UserRole.SELLER)
public class SellerInquiryAnswerController {

    private final InquiryQueryService inquiryQueryService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<InquiryDetailResponse>>> findAnswers(
            @CurrentUser AuthUser user,
            @PathVariable String shopId,
            @ModelAttribute ShopAnswerSearchRequest request
    ) {
        PageResult<InquiryDetailResponse> result = inquiryQueryService
                .findShopAnswers(request.toCondition(shopId, user.accountId().toString()))
                .map(InquiryDetailResponse::from);
        return ApiResponses.ok(result);
    }
}
