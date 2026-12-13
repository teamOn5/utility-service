package com.teamon5.livepick.inquiry.presentation.controller;

import com.msa.common.auth.AuthHeaders;
import com.teamon5.livepick.inquiry.domain.enums.InquiryMediaPurpose;
import com.teamon5.livepick.inquiry.domain.enums.InquiryMediaType;
import com.teamon5.livepick.inquiry.domain.model.InquiryMedia;
import com.teamon5.livepick.inquiry.domain.repository.InquiryMediaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class InquiryCreateApiTest {

    private static final String BUYER_A = "11111111-1111-1111-1111-111111111111";
    private static final String BUYER_B = "22222222-2222-2222-2222-222222222222";
    private static final String SHOP_1 = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa";
    private static final String CONTENT = "LIVE PICK 고객센터에 문의드립니다. 내용 본문입니다.";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InquiryMediaRepository inquiryMediaRepository;

    @Test
    void 고객센터_문의는_대기_상태로_등록된다() throws Exception {
        mockMvc.perform(post("/api/v1/inquiries")
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(systemBody(CONTENT, "[]")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.inquiryId").isNotEmpty())
                .andExpect(jsonPath("$.data.inquiryNo").value(org.hamcrest.Matchers.startsWith("INQ-")))
                .andExpect(jsonPath("$.data.status").value("WAITING"));
    }

    @Test
    void 쇼핑몰_문의는_쇼핑몰_ID가_없으면_등록할_수_없다() throws Exception {
        mockMvc.perform(post("/api/v1/inquiries")
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"DELIVERY","recipientType":"SHOP","title":"배송 문의","content":"%s"}
                                """.formatted(CONTENT)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 본문이_20자_미만이면_400을_반환한다() throws Exception {
        mockMvc.perform(post("/api/v1/inquiries")
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(systemBody("짧은 문의", "[]")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 업로드를_완료한_본인_첨부파일은_함께_등록된다() throws Exception {
        String mediaId = completedMedia(BUYER_A);

        mockMvc.perform(post("/api/v1/inquiries")
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(systemBody(CONTENT, "[\"" + mediaId + "\"]")))
                .andExpect(status().isCreated());
    }

    @Test
    void 다른_사용자가_올린_첨부파일은_403을_반환한다() throws Exception {
        String mediaId = completedMedia(BUYER_B);

        mockMvc.perform(post("/api/v1/inquiries")
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(systemBody(CONTENT, "[\"" + mediaId + "\"]")))
                .andExpect(status().isForbidden());
    }

    @Test
    void 업로드가_끝나지_않은_첨부파일은_400을_반환한다() throws Exception {
        String mediaId = pendingMedia(BUYER_A);

        mockMvc.perform(post("/api/v1/inquiries")
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(systemBody(CONTENT, "[\"" + mediaId + "\"]")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 존재하지_않는_첨부파일은_404를_반환한다() throws Exception {
        mockMvc.perform(post("/api/v1/inquiries")
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(systemBody(CONTENT, "[\"99999999-9999-9999-9999-999999999999\"]")))
                .andExpect(status().isNotFound());
    }

    @Test
    void 주문_ID와_주문번호를_함께_보내면_등록된다() throws Exception {
        mockMvc.perform(post("/api/v1/inquiries")
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"DELIVERY","recipientType":"SHOP","shopId":"%s",
                                 "orderId":"cccccccc-cccc-cccc-cccc-cccccccccccc","orderNo":"ORD-8492048",
                                 "title":"배송 문의","content":"%s"}
                                """.formatted(SHOP_1, CONTENT)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.inquiryNo").value(org.hamcrest.Matchers.startsWith("INQ-")));
    }

    @Test
    void 주문_ID만_있고_주문번호가_없으면_400을_반환한다() throws Exception {
        mockMvc.perform(post("/api/v1/inquiries")
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"DELIVERY","recipientType":"SHOP","shopId":"%s",
                                 "orderId":"cccccccc-cccc-cccc-cccc-cccccccccccc",
                                 "title":"배송 문의","content":"%s"}
                                """.formatted(SHOP_1, CONTENT)))
                .andExpect(status().isBadRequest());
    }

    private String systemBody(String content, String mediaIdsJson) {
        return """
                {"type":"USER","recipientType":"SYSTEM","title":"고객센터 문의","content":"%s","attachmentMediaIds":%s}
                """.formatted(content, mediaIdsJson);
    }

    private String completedMedia(String uploaderUuid) {
        InquiryMedia media = InquiryMedia.issue(
                InquiryMediaType.IMAGE, InquiryMediaPurpose.INQUIRY_ATTACHMENT,
                "a.png", "inquiry/a.png", "image/png", 1024L, uploaderUuid, LocalDateTime.now());
        media.complete(uploaderUuid, "https://cdn.example.com/inquiry/a.png", LocalDateTime.now());
        return inquiryMediaRepository.save(media).getMediaUuid();
    }

    private String pendingMedia(String uploaderUuid) {
        InquiryMedia media = InquiryMedia.issue(
                InquiryMediaType.IMAGE, InquiryMediaPurpose.INQUIRY_ATTACHMENT,
                "b.png", "inquiry/b.png", "image/png", 1024L, uploaderUuid, LocalDateTime.now());
        return inquiryMediaRepository.save(media).getMediaUuid();
    }

    private HttpHeaders headers(String accountId) {
        HttpHeaders headers = new HttpHeaders();
        headers.add(AuthHeaders.ACCOUNT_ID, accountId);
        headers.add(AuthHeaders.USER_ROLE, "MEMBER");
        return headers;
    }
}
