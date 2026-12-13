package com.teamon5.livepick.inquiry.presentation.controller;

import com.msa.common.auth.AuthUser;
import com.msa.common.auth.CurrentUser;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.ApiResponses;
import com.teamon5.livepick.inquiry.application.service.InquiryMediaCommandService;
import com.teamon5.livepick.inquiry.application.service.InquiryMediaQueryService;
import com.teamon5.livepick.inquiry.presentation.dto.MediaCompleteResponse;
import com.teamon5.livepick.inquiry.presentation.dto.UploadUrlRequest;
import com.teamon5.livepick.inquiry.presentation.dto.UploadUrlResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/inquiries/media")
@RequiredArgsConstructor
public class InquiryMediaController {

    private final InquiryMediaCommandService inquiryMediaCommandService;
    private final InquiryMediaQueryService inquiryMediaQueryService;

    @PostMapping("/upload-url")
    public ResponseEntity<ApiResponse<UploadUrlResponse>> issueUploadUrl(
            @CurrentUser AuthUser user,
            @Valid @RequestBody UploadUrlRequest request
    ) {
        return ApiResponses.ok(UploadUrlResponse.from(
                inquiryMediaCommandService.issueUploadUrl(request.toCommand(user.accountId().toString(), user.role()))));
    }

    @PostMapping("/{uploadId}/complete")
    public ResponseEntity<ApiResponse<MediaCompleteResponse>> complete(
            @CurrentUser AuthUser user,
            @PathVariable String uploadId
    ) {
        return ApiResponses.ok(MediaCompleteResponse.from(
                inquiryMediaCommandService.complete(user.accountId().toString(), uploadId)));
    }

    // 첨부 열람: 권한을 확인한 뒤 짧게 유효한 presigned URL로 302 리다이렉트한다
    @GetMapping("/{mediaId}")
    public ResponseEntity<Void> download(
            @CurrentUser AuthUser user,
            @PathVariable String mediaId
    ) {
        String downloadUrl = inquiryMediaQueryService.findDownloadUrl(user.accountId().toString(), mediaId);
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(downloadUrl)).build();
    }
}
