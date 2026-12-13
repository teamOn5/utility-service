package com.teamon5.livepick.inquiry.domain.model;

import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.inquiry.domain.enums.InquiryStatus;
import com.teamon5.livepick.inquiry.domain.enums.InquirySubtype;
import com.teamon5.livepick.inquiry.domain.enums.InquiryType;
import com.teamon5.livepick.inquiry.error.InquiryErrorCode;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InquiryTest {

    private static final String USER_UUID = "11111111-1111-1111-1111-111111111111";
    private static final String STORE_UUID = "22222222-2222-2222-2222-222222222222";
    private static final String ORDER_UUID = "33333333-3333-3333-3333-333333333333";
    private static final String CONTENT = "주문한 상품이 아직 도착하지 않았습니다. 확인 부탁드립니다.";

    @Test
    void 쇼핑몰_문의를_등록하면_답변_대기_상태다() {
        Inquiry inquiry = createShopInquiry(ORDER_UUID, "ORD-8492048", null);

        assertThat(inquiry.getPublicId()).hasSize(36);
        assertThat(inquiry.getInquiryStatus()).isEqualTo(InquiryStatus.WAITING);
        assertThat(inquiry.isWrittenBy(USER_UUID)).isTrue();
        assertThat(inquiry.isReceivedBy(STORE_UUID)).isTrue();
        assertThat(inquiry.hasRelatedOrder()).isTrue();
    }

    @Test
    void 쇼핑몰_문의에_쇼핑몰이_없으면_예외() {
        assertThatThrownBy(() -> Inquiry.create(
                "INQ-20261213-001", USER_UUID, InquiryType.SHOP, null, InquirySubtype.ETC,
                null, null, null, null, "문의", CONTENT))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(InquiryErrorCode.INQUIRY_STORE_REQUIRED);
    }

    @Test
    void 고객센터_문의에_쇼핑몰이_있으면_예외() {
        assertThatThrownBy(() -> Inquiry.create(
                "INQ-20261213-001", USER_UUID, InquiryType.SYSTEM, STORE_UUID, InquirySubtype.USER,
                null, null, null, null, "문의", CONTENT))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(InquiryErrorCode.INQUIRY_STORE_NOT_ALLOWED);
    }

    @Test
    void 주문번호_없이_주문_UUID만_있으면_예외() {
        assertThatThrownBy(() -> createShopInquiry(ORDER_UUID, null, null))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(InquiryErrorCode.INQUIRY_INVALID_ORDER_REFERENCE);
    }

    @Test
    void 주문_없이_주문_상품만_있으면_예외() {
        assertThatThrownBy(() -> createShopInquiry(null, null, "44444444-4444-4444-4444-444444444444"))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(InquiryErrorCode.INQUIRY_INVALID_ORDER_REFERENCE);
    }

    @Test
    void 본문이_20자_미만이면_예외() {
        assertThatThrownBy(() -> Inquiry.create(
                "INQ-20261213-001", USER_UUID, InquiryType.SYSTEM, null, InquirySubtype.ETC,
                null, null, null, null, "문의", "짧은 본문"))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void 답변을_등록하면_답변_완료_상태다() {
        Inquiry inquiry = createShopInquiry(null, null, null);
        LocalDateTime repliedAt = LocalDateTime.of(2026, 12, 13, 10, 0);

        inquiry.reply("확인 후 안내드리겠습니다.", STORE_UUID, "라이브픽 스토어", true, repliedAt);

        assertThat(inquiry.isAnswered()).isTrue();
        assertThat(inquiry.getReplyContent()).isEqualTo("확인 후 안내드리겠습니다.");
        assertThat(inquiry.isReplyNotifyCustomer()).isTrue();
        assertThat(inquiry.getRepliedAt()).isEqualTo(repliedAt);
    }

    @Test
    void 답변은_한_번만_등록할_수_있다() {
        Inquiry inquiry = createShopInquiry(null, null, null);
        inquiry.reply("첫 답변입니다.", STORE_UUID, "스토어", false, LocalDateTime.now());

        assertThatThrownBy(() -> inquiry.reply("두 번째 답변", STORE_UUID, "스토어", false, LocalDateTime.now()))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(InquiryErrorCode.INQUIRY_ALREADY_ANSWERED);
    }

    @Test
    void 답변된_문의는_수정할_수_없다() {
        Inquiry inquiry = createShopInquiry(null, null, null);
        inquiry.reply("답변입니다.", STORE_UUID, "스토어", false, LocalDateTime.now());

        assertThatThrownBy(() -> inquiry.update(InquirySubtype.ETC, "수정 제목", CONTENT))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(InquiryErrorCode.INQUIRY_ALREADY_ANSWERED);
    }

    private Inquiry createShopInquiry(String orderUuid, String orderNo, String orderItemUuid) {
        return Inquiry.create(
                "INQ-20261213-001",
                USER_UUID,
                InquiryType.SHOP,
                STORE_UUID,
                InquirySubtype.DELIVERY,
                orderUuid,
                orderNo,
                orderItemUuid,
                null,
                "배송 문의",
                CONTENT
        );
    }
}
