package com.teamon5.livepick.inquiry.infrastructure.storage;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.inquiry.application.client.InquiryMediaStorageClient;
import com.teamon5.livepick.inquiry.application.dto.StoredObject;
import com.teamon5.livepick.inquiry.error.InquiryErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class S3InquiryMediaStorageClient implements InquiryMediaStorageClient {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final InquiryMediaS3Properties properties;

    @Override
    public String presignUpload(String key, String contentType, Duration validity) {
        PutObjectPresignRequest request = PutObjectPresignRequest.builder()
                .signatureDuration(validity)
                .putObjectRequest(PutObjectRequest.builder()
                        .bucket(properties.bucket())
                        .key(key)
                        .contentType(contentType)
                        .build())
                .build();
        try {
            return s3Presigner.presignPutObject(request).url().toString();
        } catch (SdkException e) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_STORAGE_FAILED, e);
        }
    }

    @Override
    public String presignDownload(String key, Duration validity) {
        GetObjectPresignRequest request = GetObjectPresignRequest.builder()
                .signatureDuration(validity)
                .getObjectRequest(GetObjectRequest.builder()
                        .bucket(properties.bucket())
                        .key(key)
                        .build())
                .build();
        try {
            return s3Presigner.presignGetObject(request).url().toString();
        } catch (SdkException e) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_STORAGE_FAILED, e);
        }
    }

    @Override
    public Optional<StoredObject> findObject(String key) {
        try {
            HeadObjectResponse head = s3Client.headObject(HeadObjectRequest.builder()
                    .bucket(properties.bucket())
                    .key(key)
                    .build());
            return Optional.of(new StoredObject(head.contentLength(), head.contentType()));
        } catch (NoSuchKeyException e) {
            return Optional.empty();
        } catch (SdkException e) {
            throw new BusinessException(InquiryErrorCode.INQUIRY_MEDIA_STORAGE_FAILED, e);
        }
    }
}
