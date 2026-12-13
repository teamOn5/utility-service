package com.teamon5.livepick.inquiry.presentation.controller;

import com.jayway.jsonpath.JsonPath;
import com.msa.common.auth.AuthHeaders;
import com.teamon5.livepick.inquiry.application.client.InquiryMediaStorageClient;
import com.teamon5.livepick.inquiry.application.dto.StoredObject;
import com.teamon5.livepick.inquiry.domain.model.Inquiry;
import com.teamon5.livepick.inquiry.domain.repository.InquiryRepository;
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
import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class InquiryUpdateApiTest {

    private static final String BUYER_A = "11111111-1111-1111-1111-111111111111";
    private static final String BUYER_B = "22222222-2222-2222-2222-222222222222";
    private static final String ORDER_ID = "dddddddd-dddd-dddd-dddd-dddddddddddd";
    private static final String CONTENT = "LIVE PICK 고객센터에 문의드립니다. 내용 본문입니다.";
    private static final String UPLOAD_BODY = """
            {"originalFileName":"proof.png","contentType":"image/png","fileSize":1024,"purpose":"INQUIRY_ATTACHMENT"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InquiryRepository inquiryRepository;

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
    void 작성자는_보낸_필드만_수정하고_나머지는_그대로_둔다() throws Exception {
        String inquiryId = createInquiry(BUYER_A, "원래 제목", "null");

        mockMvc.perform(patch("/api/v1/inquiries/{inquiryId}", inquiryId)
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"새 제목\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.inquiryId").value(inquiryId))
                .andExpect(jsonPath("$.data.status").value("WAITING"))
                .andExpect(jsonPath("$.data.updatedAt").isNotEmpty());

        mockMvc.perform(get("/api/v1/inquiries/{inquiryId}", inquiryId).headers(headers(BUYER_A)))
                .andExpect(jsonPath("$.data.title").value("새 제목"))
                .andExpect(jsonPath("$.data.content").value(CONTENT));
    }

    @Test
    void 작성자가_아니면_403을_반환한다() throws Exception {
        String inquiryId = createInquiry(BUYER_A, "원래 제목", "null");

        mockMvc.perform(patch("/api/v1/inquiries/{inquiryId}", inquiryId)
                        .headers(headers(BUYER_B))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"새 제목\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("INQUIRY4033"));
    }

    @Test
    void 답변이_등록된_문의는_수정할_수_없다() throws Exception {
        String inquiryId = createInquiry(BUYER_A, "원래 제목", "null");
        Inquiry inquiry = inquiryRepository.findByPublicId(inquiryId).orElseThrow();
        inquiry.reply("답변", BUYER_B, "담당자", false, LocalDateTime.now());
        inquiryRepository.save(inquiry);

        mockMvc.perform(patch("/api/v1/inquiries/{inquiryId}", inquiryId)
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"새 제목\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void 주문_연동은_보내지_않으면_유지되고_null이면_해제된다() throws Exception {
        String inquiryId = createInquiry(BUYER_A, "원래 제목", "{\"orderId\":\"" + ORDER_ID + "\",\"orderNo\":\"ORD-1\"}");

        mockMvc.perform(patch("/api/v1/inquiries/{inquiryId}", inquiryId)
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"변경\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/inquiries/{inquiryId}", inquiryId).headers(headers(BUYER_A)))
                .andExpect(jsonPath("$.data.relatedOrderNo").value("ORD-1"));

        mockMvc.perform(patch("/api/v1/inquiries/{inquiryId}", inquiryId)
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":null}"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/inquiries/{inquiryId}", inquiryId).headers(headers(BUYER_A)))
                .andExpect(jsonPath("$.data.relatedOrderNo").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void 제목이_50자를_넘으면_400을_반환한다() throws Exception {
        String inquiryId = createInquiry(BUYER_A, "원래 제목", "null");

        mockMvc.perform(patch("/api/v1/inquiries/{inquiryId}", inquiryId)
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + "가".repeat(51) + "\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 첨부를_보내면_전체를_교체하고_떨어진_파일은_다시_쓸_수_있다() throws Exception {
        String mediaA = completedMedia(BUYER_A);
        String mediaB = completedMedia(BUYER_A);
        String inquiryId = createInquiry(BUYER_A, "원래 제목", "null", "[\"" + mediaA + "\"]");

        mockMvc.perform(patch("/api/v1/inquiries/{inquiryId}", inquiryId)
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"attachmentMediaIds\":[\"" + mediaB + "\"]}"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/v1/inquiries/{inquiryId}", inquiryId)
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"attachmentMediaIds\":[\"" + mediaA + "\"]}"))
                .andExpect(status().isOk());
    }

    @Test
    void 제목을_null로_보내면_400을_반환한다() throws Exception {
        String inquiryId = createInquiry(BUYER_A, "원래 제목", "null");

        mockMvc.perform(patch("/api/v1/inquiries/{inquiryId}", inquiryId)
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":null}"))
                .andExpect(status().isBadRequest());
    }

    private String createInquiry(String userUuid, String title, String orderJson) throws Exception {
        return createInquiry(userUuid, title, orderJson, "[]");
    }

    private String createInquiry(String userUuid, String title, String orderJson, String mediaIdsJson) throws Exception {
        String order = "null".equals(orderJson) ? "" : orderJson.substring(1, orderJson.length() - 1) + ",";
        MvcResult result = mockMvc.perform(post("/api/v1/inquiries")
                        .headers(headers(userUuid))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {%s"type":"USER","recipientType":"SYSTEM","title":"%s",
                                 "content":"%s","attachmentMediaIds":%s}
                                """.formatted(order, title, CONTENT, mediaIdsJson)))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.data.inquiryId");
    }

    private String completedMedia(String uploaderUuid) throws Exception {
        MvcResult issued = mockMvc.perform(post("/api/v1/inquiries/media/upload-url")
                        .headers(headers(uploaderUuid))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UPLOAD_BODY))
                .andExpect(status().isOk())
                .andReturn();
        String uploadId = JsonPath.read(issued.getResponse().getContentAsString(), "$.data.uploadId");

        MvcResult completed = mockMvc.perform(post("/api/v1/inquiries/media/{uploadId}/complete", uploadId)
                        .headers(headers(uploaderUuid)))
                .andExpect(status().isOk())
                .andReturn();
        return JsonPath.read(completed.getResponse().getContentAsString(), "$.data.mediaId");
    }

    private HttpHeaders headers(String accountId) {
        HttpHeaders headers = new HttpHeaders();
        headers.add(AuthHeaders.ACCOUNT_ID, accountId);
        headers.add(AuthHeaders.USER_ROLE, "MEMBER");
        return headers;
    }
}
