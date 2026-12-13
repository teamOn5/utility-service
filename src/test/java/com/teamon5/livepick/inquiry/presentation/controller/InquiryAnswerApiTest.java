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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class InquiryAnswerApiTest {

    private static final String BUYER = "11111111-1111-1111-1111-111111111111";
    private static final String SELLER = "33333333-3333-3333-3333-333333333333";
    private static final String SHOP_1 = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa";
    private static final String SHOP_2 = "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb";
    private static final String QUESTION = "배송이 언제 시작되나요? 주문 후 상태가 변하지 않습니다.";
    private static final String ANSWER = "안녕하세요, 오늘 출고되어 내일 도착 예정입니다.";
    private static final String UPLOAD_BODY = """
            {"originalFileName":"reply.png","contentType":"image/png","fileSize":1024,"purpose":"INQUIRY_REPLY_ATTACHMENT"}
            """;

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
    void 판매자는_대기_문의에_답변을_등록하고_ANSWERED가_된다() throws Exception {
        String inquiryId = createShopInquiry();

        mockMvc.perform(post("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(answerBody(ANSWER, "[]", "true")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.inquiryId").value(inquiryId))
                .andExpect(jsonPath("$.data.status").value("ANSWERED"))
                .andExpect(jsonPath("$.data.answeredAt").isNotEmpty());

        mockMvc.perform(get("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER")))
                .andExpect(jsonPath("$.data.replyContent").value(ANSWER));
    }

    @Test
    void 이미_답변된_문의에_다시_답변하면_409를_반환한다() throws Exception {
        String inquiryId = createShopInquiry();
        answer(inquiryId, "[]");

        mockMvc.perform(post("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(answerBody(ANSWER, "[]", "true")))
                .andExpect(status().isConflict());
    }

    @Test
    void 다른_쇼핑몰의_문의에_답변하면_403을_반환한다() throws Exception {
        String inquiryId = createShopInquiry();

        mockMvc.perform(post("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_2, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(answerBody(ANSWER, "[]", "true")))
                .andExpect(status().isForbidden());
    }

    @Test
    void 회원은_답변을_등록할_수_없다() throws Exception {
        String inquiryId = createShopInquiry();

        mockMvc.perform(post("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(BUYER, "MEMBER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(answerBody(ANSWER, "[]", "true")))
                .andExpect(status().isForbidden());
    }

    @Test
    void 본문이_비어_있으면_400을_반환한다() throws Exception {
        String inquiryId = createShopInquiry();

        mockMvc.perform(post("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(answerBody(" ", "[]", "true")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 답변_첨부_업로드_완료_mediaId를_답변에_연결한다() throws Exception {
        String inquiryId = createShopInquiry();
        String mediaId = completedReplyMedia(SELLER);

        mockMvc.perform(post("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(answerBody(ANSWER, "[\"" + mediaId + "\"]", "false")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("ANSWERED"));
    }

    @Test
    void 문의_첨부_용도의_mediaId는_답변에_연결할_수_없다() throws Exception {
        String inquiryId = createShopInquiry();
        String questionMediaId = completedQuestionMedia(SELLER);

        mockMvc.perform(post("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(answerBody(ANSWER, "[\"" + questionMediaId + "\"]", "true")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 판매자가_아니면_답변_첨부_업로드_URL을_받을_수_없다() throws Exception {
        mockMvc.perform(post("/api/v1/inquiries/media/upload-url")
                        .headers(headers(BUYER, "MEMBER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UPLOAD_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void 임시저장은_200을_반환하고_문의_상태는_대기_그대로다() throws Exception {
        String inquiryId = createShopInquiry();

        mockMvc.perform(post("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"content":"임시 답변입니다.","attachmentMediaIds":[],"notifyCustomer":false,"status":"DRAFT"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("WAITING"))
                .andExpect(jsonPath("$.data.answerStatus").value("DRAFT"))
                .andExpect(jsonPath("$.data.answeredAt").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void 임시저장한_답변은_상세에_보이고_발행하면_비워진다() throws Exception {
        String inquiryId = createShopInquiry();
        mockMvc.perform(post("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"content":"임시 답변입니다.","status":"DRAFT"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER")))
                .andExpect(jsonPath("$.data.status").value("WAITING"))
                .andExpect(jsonPath("$.data.answerDraft.content").value("임시 답변입니다."));

        mockMvc.perform(post("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(answerBody(ANSWER, "[]", "true")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.answerStatus").value("PUBLISHED"));

        mockMvc.perform(get("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER")))
                .andExpect(jsonPath("$.data.status").value("ANSWERED"))
                .andExpect(jsonPath("$.data.answerDraft").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void 다른_쇼핑몰은_임시저장_답변을_볼_수_없다() throws Exception {
        String inquiryId = createShopInquiry();
        mockMvc.perform(post("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"content":"임시 답변입니다.","status":"DRAFT"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}", SHOP_2, inquiryId)
                        .headers(headers(SELLER, "SELLER")))
                .andExpect(jsonPath("$.data.answerDraft").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void 임시저장을_여러_번_하면_마지막_내용으로_덮어쓴다() throws Exception {
        String inquiryId = createShopInquiry();
        for (String content : new String[] {"첫 번째", "두 번째"}) {
            mockMvc.perform(post("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                            .headers(headers(SELLER, "SELLER"))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"content":"%s","status":"DRAFT"}
                                    """.formatted(content)))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(get("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER")))
                .andExpect(jsonPath("$.data.answerDraft.content").value("두 번째"));
    }

    @Test
    void 발행할_본문이_비어_있으면_400을_반환한다() throws Exception {
        String inquiryId = createShopInquiry();

        mockMvc.perform(post("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"content":" ","status":"PUBLISHED"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 이미_답변된_문의에는_임시저장도_할_수_없다() throws Exception {
        String inquiryId = createShopInquiry();
        answer(inquiryId, "[]");

        mockMvc.perform(post("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"content":"늦은 임시 답변","status":"DRAFT"}
                                """))
                .andExpect(status().isConflict());
    }

    private String createShopInquiry() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/inquiries")
                        .headers(headers(BUYER, "MEMBER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"DELIVERY","recipientType":"SHOP","shopId":"%s",
                                 "title":"배송 문의","content":"%s","attachmentMediaIds":[]}
                                """.formatted(SHOP_1, QUESTION)))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.data.inquiryId");
    }

    private void answer(String inquiryId, String mediaIdsJson) throws Exception {
        mockMvc.perform(post("/api/v1/seller/shops/{shopId}/inquiries/{inquiryId}/answers", SHOP_1, inquiryId)
                        .headers(headers(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(answerBody(ANSWER, mediaIdsJson, "true")))
                .andExpect(status().isCreated());
    }

    private String completedReplyMedia(String sellerUuid) throws Exception {
        return completedMedia(sellerUuid, "SELLER", UPLOAD_BODY);
    }

    // 문의 첨부 용도(INQUIRY_ATTACHMENT)로 올린 파일: 답변 첨부로 쓰면 용도 불일치
    private String completedQuestionMedia(String uploaderUuid) throws Exception {
        return completedMedia(uploaderUuid, "SELLER", """
                {"originalFileName":"proof.png","contentType":"image/png","fileSize":1024,"purpose":"INQUIRY_ATTACHMENT"}
                """);
    }

    private String completedMedia(String userUuid, String role, String body) throws Exception {
        MvcResult issued = mockMvc.perform(post("/api/v1/inquiries/media/upload-url")
                        .headers(headers(userUuid, role))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        String uploadId = JsonPath.read(issued.getResponse().getContentAsString(), "$.data.uploadId");

        MvcResult completed = mockMvc.perform(post("/api/v1/inquiries/media/{uploadId}/complete", uploadId)
                        .headers(headers(userUuid, role)))
                .andExpect(status().isOk())
                .andReturn();
        return JsonPath.read(completed.getResponse().getContentAsString(), "$.data.mediaId");
    }

    private String answerBody(String content, String mediaIdsJson, String notifyCustomer) {
        return """
                {"content":"%s","attachmentMediaIds":%s,"notifyCustomer":%s}
                """.formatted(content, mediaIdsJson, notifyCustomer);
    }

    private HttpHeaders headers(String accountId, String role) {
        HttpHeaders headers = new HttpHeaders();
        headers.add(AuthHeaders.ACCOUNT_ID, accountId);
        headers.add(AuthHeaders.USER_ROLE, role);
        return headers;
    }
}
