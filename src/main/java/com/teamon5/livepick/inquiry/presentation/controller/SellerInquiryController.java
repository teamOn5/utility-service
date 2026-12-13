package com.teamon5.livepick.inquiry.presentation.controller;

import com.msa.common.auth.RequireRole;
import com.msa.common.core.page.PageResult;
import com.msa.common.core.type.UserRole;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.inquiry.application.service.InquiryQueryService;
import com.teamon5.livepick.inquiry.presentation.dto.InquiryDetailResponse;
import com.teamon5.livepick.inquiry.presentation.dto.InquiryListResponse;
import com.teamon5.livepick.inquiry.presentation.dto.InquiryStatusCountResponse;
import com.teamon5.livepick.inquiry.presentation.dto.ShopInquirySearchRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/seller/shops/{shopId}/inquiries")
@RequiredArgsConstructor
@RequireRole(UserRole.SELLER)
public class SellerInquiryController {

    private final InquiryQueryService inquiryQueryService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResult<InquiryListResponse>>> findShopInquiries(
            @PathVariable String shopId,
            @ModelAttribute ShopInquirySearchRequest request
    ) {
        PageResult<InquiryListResponse> result = inquiryQueryService
                .findShopInquiries(request.toCondition(shopId))
                .map(InquiryListResponse::from);
        return ApiResponses.ok(result);
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<InquiryStatusCountResponse>> countShopInquiries(
            @PathVariable String shopId
    ) {
        return ApiResponses.ok(InquiryStatusCountResponse.from(
                inquiryQueryService.countShopInquiries(shopId)));
    }

    @GetMapping("/{inquiryId}")
    public ResponseEntity<ApiResponse<InquiryDetailResponse>> findShopInquiry(
            @PathVariable String shopId,
            @PathVariable String inquiryId
    ) {
        return ApiResponses.ok(InquiryDetailResponse.from(
                inquiryQueryService.findShopInquiry(inquiryId)));
    }
}
