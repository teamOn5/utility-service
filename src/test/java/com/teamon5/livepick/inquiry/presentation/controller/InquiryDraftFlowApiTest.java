package com.teamon5.livepick.inquiry.presentation.controller;

import com.jayway.jsonpath.JsonPath;
import com.msa.common.auth.AuthHeaders;
import com.teamon5.livepick.inquiry.application.client.InquiryMediaStorageClient;
import com.teamon5.livepick.inquiry.application.dto.StoredObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 임시저장 흐름 한 테이블 검증: 회원 문의 DRAFT → WAITING, 판매자 답변 임시저장 → 발행
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class InquiryDraftFlowApiTest {

    private static final String BUYER = "11111111-1111-1111-1111-111111111111";
    private static final String SELLER = "33333333-3333-3333-3333-333333333333";
    private static final String SHOP_1 = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa";
    private static final String CONTENT = "배송이 언제 시작되나요? 주문 후 상태가 변하지 않습니다.";
    private static final String ANSWER = "안녕하세요, 오늘 출고되어 내일 도착 예정입니다.";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InquiryMediaStorageClient inquiryMediaStorageClient;

    @BeforeEach
    void stubStorage() {
        when(inquiryMediaStorageClient.presignUpload(anyString(), anyString(), any(Duration.class)))
                .thenReturn("https://s3.example.com/put-url");
        when(inquiryMediaStorageClient.findObject(anyString()))
                .thenReturn(Optional.of(new StoredObject(1024L, "image/png")));
    }

    @Test
    void 회원_임시저장_문의는_작성자만_보고_판매자_목록과_상세에는_없다() throws Exception {
        String inquiryId = createQuestion("DRAFT", "");

        mockMvc.perform(get("/api/v1/inquiries/{inquiryId}", inquiryId).headers(headers(BUYER, "MEMBER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DRAFT"));
        mockMvc.perform(get("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER")))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/seller/shops/{shopId}/inquiries", SHOP_1)
                        .headers(headers(SELLER, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));
        mockMvc.perform(get("/api/v1/seller/shops/{shopId}/inquiries", SHOP_1)
                        .param("status", "DRAFT")
                        .headers(headers(SELLER, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));
    }

    @Test
    void 임시저장_문의를_발행하면_판매자에게_보인다() throws Exception {
        String inquiryId = createQuestion("DRAFT", "");

        mockMvc.perform(patch("/api/v1/inquiries/{inquiryId}", inquiryId)
                        .headers(headers(BUYER, "MEMBER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"배송 문의\",\"content\":\"" + CONTENT + "\",\"status\":\"WAITING\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("WAITING"));

        mockMvc.perform(get("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("WAITING"));
    }

    @Test
    void 발행할_때_제목이_비어_있으면_400을_반환한다() throws Exception {
        String inquiryId = createQuestion("DRAFT", "");

        mockMvc.perform(patch("/api/v1/inquiries/{inquiryId}", inquiryId)
                        .headers(headers(BUYER, "MEMBER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"WAITING\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 발행된_문의를_임시저장으로_되돌리면_409를_반환한다() throws Exception {
        String inquiryId = createQuestion("WAITING", "");

        mockMvc.perform(patch("/api/v1/inquiries/{inquiryId}", inquiryId)
                        .headers(headers(BUYER, "MEMBER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DRAFT\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INQUIRY4094"));
    }

    @Test
    void 답변_임시저장은_판매자_상세에_보이고_발행하면_답변완료가_된다() throws Exception {
        String inquiryId = createQuestion("WAITING", "");

        mockMvc.perform(post("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"" + ANSWER + "\",\"status\":\"DRAFT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.answerStatus").value("DRAFT"));

        mockMvc.perform(get("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER")))
                .andExpect(jsonPath("$.data.status").value("WAITING"))
                .andExpect(jsonPath("$.data.answerDraft.content").value(ANSWER))
                .andExpect(jsonPath("$.data.answerDraft.notifyCustomer").value(true));

        mockMvc.perform(patch("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"수정한 답변입니다. 내일 도착 예정입니다.\",\"status\":\"PUBLISHED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ANSWERED"))
                .andExpect(jsonPath("$.data.answerStatus").value("PUBLISHED"));

        mockMvc.perform(get("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER")))
                .andExpect(jsonPath("$.data.status").value("ANSWERED"))
                .andExpect(jsonPath("$.data.answerDraft").doesNotExist())
                .andExpect(jsonPath("$.data.replyContent").value("수정한 답변입니다. 내일 도착 예정입니다."));
    }

    @Test
    void 답변_임시저장을_일부만_수정하면_나머지는_유지된다() throws Exception {
        String inquiryId = createQuestion("WAITING", "");
        saveAnswerDraft(inquiryId, ANSWER);

        mockMvc.perform(patch("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"notifyCustomer\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.answerStatus").value("DRAFT"));

        mockMvc.perform(get("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER")))
                .andExpect(jsonPath("$.data.answerDraft.content").value(ANSWER))
                .andExpect(jsonPath("$.data.answerDraft.notifyCustomer").value(false));
    }

    @Test
    void 답변_임시저장이_없으면_수정할_수_없다() throws Exception {
        String inquiryId = createQuestion("WAITING", "");

        mockMvc.perform(patch("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"" + ANSWER + "\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("INQUIRY4042"));
    }

    @Test
    void 답변이_발행된_뒤에는_임시저장을_수정할_수_없다() throws Exception {
        String inquiryId = createQuestion("WAITING", "");
        mockMvc.perform(post("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"" + ANSWER + "\",\"status\":\"PUBLISHED\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"" + ANSWER + "\"}"))
                .andExpect(status().isConflict());
    }

    private String createQuestion(String status, String title) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/inquiries")
                        .headers(headers(BUYER, "MEMBER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"recipientType":"SHOP","shopId":"%s","status":"%s",
                                 "type":"DELIVERY","title":"%s","content":"%s","attachmentMediaIds":[]}
                                """.formatted(SHOP_1, status, "DRAFT".equals(status) ? title : "배송 문의", CONTENT)))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.data.inquiryId");
    }

    private void saveAnswerDraft(String inquiryId, String content) throws Exception {
        mockMvc.perform(post("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"" + content + "\",\"status\":\"DRAFT\"}"))
                .andExpect(status().isOk());
    }

    private HttpHeaders headers(String accountId, String role) {
        HttpHeaders headers = new HttpHeaders();
        headers.add(AuthHeaders.ACCOUNT_ID, accountId);
        headers.add(AuthHeaders.USER_ROLE, role);
        return headers;
    }
}
