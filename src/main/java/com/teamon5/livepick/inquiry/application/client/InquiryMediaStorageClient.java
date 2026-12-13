package com.teamon5.livepick.inquiry.application.client;

import com.teamon5.livepick.inquiry.application.dto.StoredObject;

import java.time.Duration;
import java.util.Optional;

public interface InquiryMediaStorageClient {

    String presignUpload(String key, String contentType, Duration validity);

    String presignDownload(String key, Duration validity);

    Optional<StoredObject> findObject(String key);
}
