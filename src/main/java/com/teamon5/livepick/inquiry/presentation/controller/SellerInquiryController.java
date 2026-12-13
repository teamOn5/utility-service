package com.teamon5.livepick.inquiry.presentation.controller;

import com.msa.common.auth.AuthUser;
import com.msa.common.auth.CurrentUser;
import com.msa.common.auth.RequireRole;
import com.msa.common.core.page.PageResult;
import com.msa.common.core.type.UserRole;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.inquiry.application.service.InquiryCommandService;
import com.teamon5.livepick.inquiry.domain.enums.InquiryAnswerStatus;
import com.teamon5.livepick.inquiry.application.service.InquiryQueryService;
import com.teamon5.livepick.inquiry.presentation.dto.InquiryAnswerRequest;
import com.teamon5.livepick.inquiry.presentation.dto.InquiryAnswerResponse;
import com.teamon5.livepick.inquiry.presentation.dto.InquiryAnswerUpdateRequest;
import com.teamon5.livepick.inquiry.presentation.dto.InquiryDetailResponse;
import com.teamon5.livepick.inquiry.presentation.dto.InquiryListResponse;
import com.teamon5.livepick.inquiry.presentation.dto.InquiryStatusCountResponse;
import com.teamon5.livepick.inquiry.presentation.dto.ShopInquirySearchRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/seller/shops/{shopId}/inquiries")
@RequiredArgsConstructor
@RequireRole(UserRole.SELLER)
public class SellerInquiryController {

    private final InquiryQueryService inquiryQueryService;
    private final InquiryCommandService inquiryCommandService;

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
                inquiryQueryService.findShopInquiry(inquiryId),
                inquiryQueryService.findAnswerDraft(shopId, inquiryId)));
    }

    // 답변 등록 (status=DRAFT 임시저장 / PUBLISHED 발행, 기본 발행). 발행은 WAITING 문의에 1회만 가능하다.
    @PostMapping("/{inquiryId}/answers")
    public ResponseEntity<ApiResponse<InquiryAnswerResponse>> answer(
            @CurrentUser AuthUser user,
            @PathVariable String shopId,
            @PathVariable String inquiryId,
            @Valid @RequestBody InquiryAnswerRequest request
    ) {
        InquiryAnswerResponse response = InquiryAnswerResponse.from(
                inquiryCommandService.answer(request.toCommand(user.accountId().toString(), shopId, inquiryId)));
        return response.answerStatus() == InquiryAnswerStatus.DRAFT
                ? ApiResponses.ok(response)
                : ApiResponses.created(response);
    }

    // 답변 임시저장 수정 (보낸 필드만 변경, status=PUBLISHED면 발행). 임시저장이 있을 때만 가능하다.
    @PatchMapping("/{inquiryId}/answers")
    public ResponseEntity<ApiResponse<InquiryAnswerResponse>> updateAnswer(
            @CurrentUser AuthUser user,
            @PathVariable String shopId,
            @PathVariable String inquiryId,
            @RequestBody InquiryAnswerUpdateRequest request
    ) {
        return ApiResponses.ok(InquiryAnswerResponse.from(
                inquiryCommandService.updateAnswer(request.toCommand(user.accountId().toString(), shopId, inquiryId))));
    }
}
