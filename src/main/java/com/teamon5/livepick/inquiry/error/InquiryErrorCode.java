package com.teamon5.livepick.inquiry.error;

import com.msa.common.core.error.ErrorCode;
import org.springframework.http.HttpStatus;

public enum InquiryErrorCode implements ErrorCode {

    INQUIRY_STORE_REQUIRED(HttpStatus.BAD_REQUEST, "INQUIRY4000", "쇼핑몰 문의는 쇼핑몰 정보가 필요합니다."),
    INQUIRY_STORE_NOT_ALLOWED(HttpStatus.BAD_REQUEST, "INQUIRY4001", "고객센터 문의에는 쇼핑몰을 지정할 수 없습니다."),
    INQUIRY_INVALID_ORDER_REFERENCE(HttpStatus.BAD_REQUEST, "INQUIRY4002", "연동 주문 정보가 올바르지 않습니다."),
    INQUIRY_ATTACHMENT_COUNT_EXCEEDED(HttpStatus.BAD_REQUEST, "INQUIRY4003", "첨부 파일은 최대 5개까지 등록할 수 있습니다."),
    INQUIRY_ATTACHMENT_TOTAL_SIZE_EXCEEDED(HttpStatus.BAD_REQUEST, "INQUIRY4004", "첨부 파일 전체 용량은 100MB를 넘을 수 없습니다."),
    INQUIRY_ATTACHMENT_NOT_UPLOADED(HttpStatus.BAD_REQUEST, "INQUIRY4005", "업로드가 완료되지 않은 파일입니다."),
    INQUIRY_ATTACHMENT_PURPOSE_MISMATCH(HttpStatus.BAD_REQUEST, "INQUIRY4006", "첨부 용도가 맞지 않는 파일입니다."),
    INQUIRY_MEDIA_FILE_SIZE_EXCEEDED(HttpStatus.BAD_REQUEST, "INQUIRY4007", "파일 하나의 용량은 20MB를 넘을 수 없습니다."),
    INQUIRY_MEDIA_CONTENT_TYPE_NOT_ALLOWED(HttpStatus.BAD_REQUEST, "INQUIRY4008", "지원하지 않는 파일 형식입니다."),
    INQUIRY_MEDIA_UPLOAD_EXPIRED(HttpStatus.BAD_REQUEST, "INQUIRY4009", "업로드 가능 시간이 만료되었습니다."),
    INQUIRY_ACCESS_DENIED(HttpStatus.FORBIDDEN, "INQUIRY4030", "문의에 접근할 권한이 없습니다."),
    INQUIRY_UPDATE_FORBIDDEN(HttpStatus.FORBIDDEN, "INQUIRY4033", "수정 권한이 없습니다."),
    INQUIRY_MEDIA_UPLOADER_MISMATCH(HttpStatus.FORBIDDEN, "INQUIRY4031", "업로드를 요청한 사용자가 아닙니다."),
    INQUIRY_MEDIA_ACCESS_DENIED(HttpStatus.FORBIDDEN, "INQUIRY4032", "첨부파일을 볼 권한이 없습니다."),
    INQUIRY_NOT_FOUND(HttpStatus.NOT_FOUND, "INQUIRY4040", "문의를 찾을 수 없습니다."),
    INQUIRY_MEDIA_NOT_FOUND(HttpStatus.NOT_FOUND, "INQUIRY4041", "첨부 파일을 찾을 수 없습니다."),
    INQUIRY_ANSWER_DRAFT_NOT_FOUND(HttpStatus.NOT_FOUND, "INQUIRY4042", "임시저장한 답변을 찾을 수 없습니다."),
    INQUIRY_ALREADY_PUBLISHED(HttpStatus.CONFLICT, "INQUIRY4093", "이미 발행된 문의입니다."),
    INQUIRY_INVALID_STATUS_CHANGE(HttpStatus.CONFLICT, "INQUIRY4094", "발행된 문의는 임시저장으로 되돌릴 수 없습니다."),
    INQUIRY_ALREADY_ANSWERED(HttpStatus.CONFLICT, "INQUIRY4090", "이미 답변이 등록된 문의입니다."),
    INQUIRY_MEDIA_ALREADY_COMPLETED(HttpStatus.CONFLICT, "INQUIRY4091", "이미 업로드가 완료된 파일입니다."),
    INQUIRY_MEDIA_ALREADY_ATTACHED(HttpStatus.CONFLICT, "INQUIRY4092", "이미 다른 문의에 첨부된 파일입니다."),
    INQUIRY_MEDIA_OBJECT_MISMATCH(HttpStatus.UNPROCESSABLE_ENTITY, "INQUIRY4220", "업로드된 파일 정보가 발급 내용과 다릅니다."),
    INQUIRY_REPLY_MEDIA_FORBIDDEN(HttpStatus.FORBIDDEN, "INQUIRY4034", "답변 첨부 권한이 없습니다."),
    INQUIRY_MEDIA_STORAGE_FAILED(HttpStatus.SERVICE_UNAVAILABLE, "INQUIRY5030", "파일 저장소 요청에 실패했습니다. 잠시 후 다시 시도해주세요.");

    private final HttpStatus status;
    private final String code;
    private final String message;

    InquiryErrorCode(HttpStatus status, String code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }

    @Override
    public HttpStatus status() {
        return status;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String message() {
        return message;
    }
}
