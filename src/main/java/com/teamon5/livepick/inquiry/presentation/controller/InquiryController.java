package com.teamon5.livepick.inquiry.presentation.controller;

import com.msa.common.auth.AuthUser;
import com.msa.common.auth.CurrentUser;
import com.msa.common.core.page.PageResult;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.inquiry.application.service.InquiryCommandService;
import com.teamon5.livepick.inquiry.application.service.InquiryQueryService;
import com.teamon5.livepick.inquiry.presentation.dto.InquiryCreateRequest;
import com.teamon5.livepick.inquiry.presentation.dto.InquiryCreateResponse;
import com.teamon5.livepick.inquiry.presentation.dto.InquiryDetailResponse;
import com.teamon5.livepick.inquiry.presentation.dto.InquiryListResponse;
import com.teamon5.livepick.inquiry.presentation.dto.InquiryStatusCountResponse;
import com.teamon5.livepick.inquiry.presentation.dto.MyInquirySearchRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/inquiries")
@RequiredArgsConstructor
public class InquiryController {

    private final InquiryQueryService inquiryQueryService;
    private final InquiryCommandService inquiryCommandService;

    @PostMapping
    public ResponseEntity<ApiResponse<InquiryCreateResponse>> create(
            @CurrentUser AuthUser user,
            @Valid @RequestBody InquiryCreateRequest request
    ) {
        return ApiResponses.created(InquiryCreateResponse.from(
                inquiryCommandService.create(request.toCommand(user.accountId().toString()))));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<PageResult<InquiryListResponse>>> findMyInquiries(
            @CurrentUser AuthUser user,
            @ModelAttribute MyInquirySearchRequest request
    ) {
        PageResult<InquiryListResponse> result = inquiryQueryService
                .findMyInquiries(request.toCondition(user.accountId().toString()))
                .map(InquiryListResponse::from);
        return ApiResponses.ok(result);
    }

    @GetMapping("/me/status-counts")
    public ResponseEntity<ApiResponse<InquiryStatusCountResponse>> countMyInquiries(@CurrentUser AuthUser user) {
        return ApiResponses.ok(InquiryStatusCountResponse.from(
                inquiryQueryService.countMyInquiries(user.accountId().toString())));
    }

    @GetMapping("/{inquiryId}")
    public ResponseEntity<ApiResponse<InquiryDetailResponse>> findMyInquiry(
            @CurrentUser AuthUser user,
            @PathVariable String inquiryId
    ) {
        return ApiResponses.ok(InquiryDetailResponse.from(
                inquiryQueryService.findMyInquiry(user.accountId().toString(), inquiryId)));
    }
}
