package com.teamon5.livepick.inquiry.infrastructure.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "inquiry.media.s3")
public record InquiryMediaS3Properties(String bucket, String region) {
}
