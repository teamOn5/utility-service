package com.teamon5.livepick.inquiry.error;

import com.msa.common.core.error.ErrorCodeValidator;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;

class InquiryErrorCodeTest {

    @Test
    void 에러_코드_형식과_HTTP_상태가_일치한다() {
        assertThatCode(() -> ErrorCodeValidator.validate(InquiryErrorCode.values()))
                .doesNotThrowAnyException();
    }
}
