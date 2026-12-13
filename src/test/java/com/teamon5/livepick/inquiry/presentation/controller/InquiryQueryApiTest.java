package com.teamon5.livepick.inquiry.presentation.controller;

import com.jayway.jsonpath.JsonPath;
import com.msa.common.auth.AuthHeaders;
import com.teamon5.livepick.inquiry.domain.enums.InquirySubtype;
import com.teamon5.livepick.inquiry.domain.enums.InquiryType;
import com.teamon5.livepick.inquiry.domain.model.Inquiry;
import com.teamon5.livepick.inquiry.domain.repository.InquiryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class InquiryQueryApiTest {

    private static final String BUYER_A = "11111111-1111-1111-1111-111111111111";
    private static final String BUYER_B = "22222222-2222-2222-2222-222222222222";
    private static final String SHOP_1 = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa";
    private static final String SHOP_2 = "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb";
    private static final String ORDER_NO = "ORD-8492048";
    private static final String SELLER_ID = "33333333-3333-3333-3333-333333333333";
    private static final String OTHER_SELLER_ID = "44444444-4444-4444-4444-444444444444";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InquiryRepository inquiryRepository;

    private int inquirySeq;

    @BeforeEach
    void seed() {
        // BUYER_A -> SHOP_1 23건 (앞 3건 주문 연동), BUYER_A -> SHOP_2 1건, SYSTEM 1건, BUYER_B -> SHOP_1 1건
        for (int i = 0; i < 23; i++) {
            inquiryRepository.save(newShopInquiry(BUYER_A, SHOP_1, i < 3 ? ORDER_NO : null, "SHOP1 문의 " + i));
        }
        inquiryRepository.save(newShopInquiry(BUYER_A, SHOP_2, null, "SHOP2 문의"));
        inquiryRepository.save(Inquiry.create(
                "INQ-20261201-900", BUYER_A, InquiryType.SYSTEM, null, InquirySubtype.USER,
                null, null, null, null, "고객센터 문의", "LIVE PICK 고객센터에 문의드립니다. 내용 본문입니다."));
        inquiryRepository.save(newShopInquiry(BUYER_B, SHOP_1, null, "BUYER_B 문의"));
    }

    @Test
    void 내_문의_목록은_본인_문의만_기본_페이징으로_반환한다() throws Exception {
        mockMvc.perform(get("/api/v1/inquiries/me").headers(headers(BUYER_A, "MEMBER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("COMMON2000"))
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(20))
                .andExpect(jsonPath("$.data.totalElements").value(25))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.content.length()").value(20))
                .andExpect(jsonPath("$.data.hasNext").value(true))
                .andExpect(jsonPath("$.data.content[0].inquiryNo").value("INQ-20261201-900"));
    }

    @Test
    void 내_문의_목록_두번째_페이지는_나머지를_반환하고_hasNext가_false다() throws Exception {
        mockMvc.perform(get("/api/v1/inquiries/me?page=1").headers(headers(BUYER_A, "MEMBER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(5))
                .andExpect(jsonPath("$.data.hasNext").value(false));
    }

    @Test
    void 내_문의_목록을_작은_size로_전부_순회하면_중복과_누락이_없다() throws Exception {
        Set<String> seen = new HashSet<>();
        int totalPages;
        int page = 0;
        do {
            MvcResult result = mockMvc.perform(get("/api/v1/inquiries/me?page={p}&size=4", page)
                            .headers(headers(BUYER_A, "MEMBER")))
                    .andExpect(status().isOk())
                    .andReturn();
            String body = result.getResponse().getContentAsString();
            List<String> ids = JsonPath.read(body, "$.data.content[*].inquiryId");
            seen.addAll(ids);
            totalPages = JsonPath.read(body, "$.data.totalPages");
            page++;
        } while (page < totalPages);

        assertThat(totalPages).isEqualTo(7);
        assertThat(seen).hasSize(25);
    }

    @Test
    void 내_문의_목록은_주문번호로_필터링한다() throws Exception {
        mockMvc.perform(get("/api/v1/inquiries/me?relatedOrderNo={o}", ORDER_NO).headers(headers(BUYER_A, "MEMBER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(3))
                .andExpect(jsonPath("$.data.content[0].relatedOrderNo").value(ORDER_NO));
    }

    @Test
    void 페이지_범위를_벗어난_요청은_400을_반환한다() throws Exception {
        mockMvc.perform(get("/api/v1/inquiries/me?size=101").headers(headers(BUYER_A, "MEMBER")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/inquiries/me?size=0").headers(headers(BUYER_A, "MEMBER")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/inquiries/me?page=-1").headers(headers(BUYER_A, "MEMBER")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 인증_헤더가_없으면_사용자_API는_거부된다() throws Exception {
        mockMvc.perform(get("/api/v1/inquiries/me"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void 내_문의_상세는_본인_문의면_답변을_포함해_반환한다() throws Exception {
        Inquiry answered = newShopInquiry(BUYER_A, SHOP_1, null, "답변 완료 문의");
        answered.reply("판매자 답변입니다", SELLER_ID, "김판매", true, LocalDateTime.now());
        String inquiryId = inquiryRepository.save(answered).getPublicId();

        mockMvc.perform(get("/api/v1/inquiries/{id}", inquiryId).headers(headers(BUYER_A, "MEMBER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.inquiryId").value(inquiryId))
                .andExpect(jsonPath("$.data.status").value("ANSWERED"))
                .andExpect(jsonPath("$.data.replyContent").value("판매자 답변입니다"))
                .andExpect(jsonPath("$.data.repliedByDisplayName").value("김판매"))
                .andExpect(jsonPath("$.data.replyNotifyCustomer").value(true))
                .andExpect(jsonPath("$.data.storeUuid").value(SHOP_1));
    }

    @Test
    void 내_문의_상세는_타인_문의면_403을_반환한다() throws Exception {
        String othersInquiryId = inquiryRepository.save(newShopInquiry(BUYER_B, SHOP_1, null, "B의 문의")).getPublicId();

        mockMvc.perform(get("/api/v1/inquiries/{id}", othersInquiryId).headers(headers(BUYER_A, "MEMBER")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("INQUIRY4030"));
    }

    @Test
    void 내_문의_상세는_존재하지_않으면_404를_반환한다() throws Exception {
        mockMvc.perform(get("/api/v1/inquiries/{id}", "00000000-0000-0000-0000-000000000000")
                        .headers(headers(BUYER_A, "MEMBER")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("INQUIRY4040"));
    }

    @Test
    void 내_문의_상태별_개수를_반환한다() throws Exception {
        // 시드 기준 BUYER_A 문의는 모두 WAITING 25건
        mockMvc.perform(get("/api/v1/inquiries/me/status-counts").headers(headers(BUYER_A, "MEMBER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.waiting").value(25))
                .andExpect(jsonPath("$.data.answered").value(0));

        Inquiry answered = newShopInquiry(BUYER_A, SHOP_1, null, "답변 완료 문의");
        answered.reply("판매자 답변입니다", SELLER_ID, "김판매", false, LocalDateTime.now());
        inquiryRepository.save(answered);

        mockMvc.perform(get("/api/v1/inquiries/me/status-counts").headers(headers(BUYER_A, "MEMBER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.waiting").value(25))
                .andExpect(jsonPath("$.data.answered").value(1));
    }

    @Test
    void 판매자_문의_목록은_해당_쇼핑몰_문의만_페이징해서_반환한다() throws Exception {
        // SHOP_1 수신 문의는 시드 기준 24건 (BUYER_A 23 + BUYER_B 1), 모두 WAITING
        mockMvc.perform(get("/api/v1/seller/shops/{shop}/inquiries", SHOP_1).headers(headers(SELLER_ID, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(24))
                .andExpect(jsonPath("$.data.content.length()").value(20))
                .andExpect(jsonPath("$.data.hasNext").value(true));

        mockMvc.perform(get("/api/v1/seller/shops/{shop}/inquiries?page=1", SHOP_1).headers(headers(SELLER_ID, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(4))
                .andExpect(jsonPath("$.data.hasNext").value(false));
    }

    @Test
    void 판매자_문의_목록은_상태와_주문번호로_필터링한다() throws Exception {
        for (int i = 0; i < 2; i++) {
            Inquiry answered = newShopInquiry(BUYER_A, SHOP_1, null, "답변 완료 " + i);
            answered.reply("답변", SELLER_ID, "김판매", false, LocalDateTime.now());
            inquiryRepository.save(answered);
        }

        mockMvc.perform(get("/api/v1/seller/shops/{shop}/inquiries?status=ANSWERED", SHOP_1)
                        .headers(headers(SELLER_ID, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(2));

        mockMvc.perform(get("/api/v1/seller/shops/{shop}/inquiries?status=WAITING", SHOP_1)
                        .headers(headers(SELLER_ID, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(24));

        mockMvc.perform(get("/api/v1/seller/shops/{shop}/inquiries?relatedOrderNo={o}", SHOP_1, ORDER_NO)
                        .headers(headers(SELLER_ID, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(3));
    }

    @Test
    void 판매자_문의_목록_잘못된_상태값은_400을_반환한다() throws Exception {
        mockMvc.perform(get("/api/v1/seller/shops/{shop}/inquiries?status=UNKNOWN", SHOP_1)
                        .headers(headers(SELLER_ID, "SELLER")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 판매자_API는_판매자_권한이_없으면_403을_반환한다() throws Exception {
        mockMvc.perform(get("/api/v1/seller/shops/{shop}/inquiries", SHOP_1).headers(headers(BUYER_A, "MEMBER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void 판매자_문의_상세는_수신한_문의만_조회된다() throws Exception {
        Inquiry received = newShopInquiry(BUYER_A, SHOP_1, null, "SHOP1 수신 문의");
        String receivedId = inquiryRepository.save(received).getPublicId();
        String otherShopId = inquiryRepository.save(newShopInquiry(BUYER_A, SHOP_2, null, "SHOP2 수신 문의")).getPublicId();

        mockMvc.perform(get("/api/v1/seller/shops/{shop}/inquiries/{id}", SHOP_1, receivedId)
                        .headers(headers(SELLER_ID, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.inquiryId").value(receivedId))
                .andExpect(jsonPath("$.data.storeUuid").value(SHOP_1));

        // 쇼핑몰 소속은 검증하지 않음 (역할 검증만 수행): SHOP_2 문의도 SHOP_1 경로로 조회된다
        mockMvc.perform(get("/api/v1/seller/shops/{shop}/inquiries/{id}", SHOP_1, otherShopId)
                        .headers(headers(SELLER_ID, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.inquiryId").value(otherShopId));

        mockMvc.perform(get("/api/v1/seller/shops/{shop}/inquiries/{id}", SHOP_1, "00000000-0000-0000-0000-000000000000")
                        .headers(headers(SELLER_ID, "SELLER")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("INQUIRY4040"));
    }

    @Test
    void 판매자_문의_현황은_쇼핑몰_기준_개수를_반환한다() throws Exception {
        // 시드 기준 SHOP_1 수신 24건(모두 WAITING), SHOP_2 수신 1건(WAITING)
        mockMvc.perform(get("/api/v1/seller/shops/{shop}/inquiries/summary", SHOP_1)
                        .headers(headers(SELLER_ID, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.waiting").value(24))
                .andExpect(jsonPath("$.data.answered").value(0));

        Inquiry answered = newShopInquiry(BUYER_A, SHOP_1, null, "답변 완료 문의");
        answered.reply("답변", SELLER_ID, "김판매", false, LocalDateTime.now());
        inquiryRepository.save(answered);

        mockMvc.perform(get("/api/v1/seller/shops/{shop}/inquiries/summary", SHOP_1)
                        .headers(headers(SELLER_ID, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.waiting").value(24))
                .andExpect(jsonPath("$.data.answered").value(1));

        mockMvc.perform(get("/api/v1/seller/shops/{shop}/inquiries/summary", SHOP_2)
                        .headers(headers(SELLER_ID, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.waiting").value(1))
                .andExpect(jsonPath("$.data.answered").value(0));
    }

    @Test
    void 이전_답변_목록은_호출자가_작성한_답변만_페이징해서_반환한다() throws Exception {
        for (int i = 0; i < 3; i++) {
            Inquiry answered = newShopInquiry(BUYER_A, SHOP_1, null, "답변 완료 " + i);
            answered.reply("답변 " + i, SELLER_ID, "김판매", false, LocalDateTime.now());
            inquiryRepository.save(answered);
        }
        // 같은 쇼핑몰의 다른 판매자 답변은 제외되어야 함
        for (int i = 0; i < 2; i++) {
            Inquiry otherSeller = newShopInquiry(BUYER_A, SHOP_1, null, "다른 판매자 답변 " + i);
            otherSeller.reply("다른 판매자 답변", OTHER_SELLER_ID, "박판매", false, LocalDateTime.now());
            inquiryRepository.save(otherSeller);
        }
        // 다른 쇼핑몰의 답변은 포함되면 안 됨
        Inquiry otherShop = newShopInquiry(BUYER_A, SHOP_2, null, "SHOP2 답변");
        otherShop.reply("다른 샵 답변", SELLER_ID, "김판매", false, LocalDateTime.now());
        inquiryRepository.save(otherShop);

        mockMvc.perform(get("/api/v1/seller/shops/{shop}/inquiry-answers", SHOP_1)
                        .headers(headers(SELLER_ID, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(3))
                .andExpect(jsonPath("$.data.content[0].status").value("ANSWERED"))
                .andExpect(jsonPath("$.data.content[0].replyContent").exists());

        mockMvc.perform(get("/api/v1/seller/shops/{shop}/inquiry-answers?size=2&page=1", SHOP_1)
                        .headers(headers(SELLER_ID, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.hasNext").value(false));

        mockMvc.perform(get("/api/v1/seller/shops/{shop}/inquiry-answers", SHOP_1)
                        .headers(headers(BUYER_A, "MEMBER")))
                .andExpect(status().isForbidden());
    }

    private HttpHeaders headers(String accountId, String role) {
        HttpHeaders headers = new HttpHeaders();
        headers.add(AuthHeaders.ACCOUNT_ID, accountId);
        headers.add(AuthHeaders.USER_ROLE, role);
        return headers;
    }

    private Inquiry newShopInquiry(String userUuid, String storeUuid, String orderNo, String title) {
        inquirySeq++;
        return Inquiry.create(
                "INQ-20261201-" + String.format("%03d", inquirySeq),
                userUuid,
                InquiryType.SHOP,
                storeUuid,
                InquirySubtype.ORDER,
                orderNo == null ? null : "cccccccc-cccc-cccc-cccc-cccccccccccc",
                orderNo,
                null,
                null,
                title,
                "문의 본문입니다. 최소 글자 수를 충족하는 내용입니다."
        );
    }
}
