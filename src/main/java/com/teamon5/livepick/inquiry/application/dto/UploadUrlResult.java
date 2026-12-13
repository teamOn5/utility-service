package com.teamon5.livepick.inquiry.application.dto;

import java.util.Map;

public record UploadUrlResult(
        String uploadId,
        String uploadUrl,
        String mediaKey,
        long expiresIn,
        Map<String, String> requiredHeaders
) {
}
