package com.teamon5.livepick.inquiry.presentation.dto;

import com.teamon5.livepick.inquiry.application.dto.UploadUrlResult;

import java.util.Map;

public record UploadUrlResponse(
        String uploadId,
        String uploadUrl,
        String mediaKey,
        long expiresIn,
        Map<String, String> requiredHeaders
) {

    public static UploadUrlResponse from(UploadUrlResult result) {
        return new UploadUrlResponse(
                result.uploadId(),
                result.uploadUrl(),
                result.mediaKey(),
                result.expiresIn(),
                result.requiredHeaders()
        );
    }
}
