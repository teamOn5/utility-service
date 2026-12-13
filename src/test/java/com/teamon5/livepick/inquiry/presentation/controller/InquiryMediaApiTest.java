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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class InquiryMediaApiTest {

    private static final String BUYER_A = "11111111-1111-1111-1111-111111111111";
    private static final String BUYER_B = "22222222-2222-2222-2222-222222222222";
    private static final String CONTENT = "LIVE PICK 고객센터에 문의드립니다. 내용 본문입니다.";
    private static final String UPLOAD_BODY = """
            {"originalFileName":"proof.png","contentType":"image/png","fileSize":1024,"purpose":"INQUIRY_ATTACHMENT"}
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
    void 업로드_URL_발급부터_완료_후_문의_등록까지_한_흐름으로_동작한다() throws Exception {
        String uploadId = issueUpload(BUYER_A);

        MvcResult completed = mockMvc.perform(post("/api/v1/inquiries/media/{uploadId}/complete", uploadId)
                        .headers(headers(BUYER_A)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.purpose").value("INQUIRY_ATTACHMENT"))
                .andReturn();
        String mediaId = JsonPath.read(completed.getResponse().getContentAsString(), "$.data.mediaId");

        mockMvc.perform(post("/api/v1/inquiries")
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"USER","recipientType":"SYSTEM","title":"증빙 첨부 문의",
                                 "content":"%s","attachmentMediaIds":["%s"]}
                                """.formatted(CONTENT, mediaId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("WAITING"));
    }

    @Test
    void 업로드_URL_응답에는_키와_필수_헤더가_포함된다() throws Exception {
        mockMvc.perform(post("/api/v1/inquiries/media/upload-url")
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UPLOAD_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.uploadUrl").value("https://s3.example.com/put-url"))
                .andExpect(jsonPath("$.data.mediaKey").value(org.hamcrest.Matchers.startsWith("inquiries/")))
                .andExpect(jsonPath("$.data.expiresIn").value(300))
                .andExpect(jsonPath("$.data.requiredHeaders.Content-Type").value("image/png"));
    }

    @Test
    void 완료를_두_번_호출하면_같은_결과를_반환한다() throws Exception {
        String uploadId = issueUpload(BUYER_A);

        String first = mockMvc.perform(post("/api/v1/inquiries/media/{uploadId}/complete", uploadId)
                        .headers(headers(BUYER_A)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String second = mockMvc.perform(post("/api/v1/inquiries/media/{uploadId}/complete", uploadId)
                        .headers(headers(BUYER_A)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat((String) JsonPath.read(second, "$.data.mediaId"))
                .isEqualTo(JsonPath.read(first, "$.data.mediaId"));
    }

    @Test
    void 다른_사용자가_완료를_요청하면_403을_반환한다() throws Exception {
        String uploadId = issueUpload(BUYER_A);

        mockMvc.perform(post("/api/v1/inquiries/media/{uploadId}/complete", uploadId)
                        .headers(headers(BUYER_B)))
                .andExpect(status().isForbidden());
    }

    @Test
    void 없는_uploadId는_404를_반환한다() throws Exception {
        mockMvc.perform(post("/api/v1/inquiries/media/{uploadId}/complete",
                        "99999999-9999-9999-9999-999999999999")
                        .headers(headers(BUYER_A)))
                .andExpect(status().isNotFound());
    }

    @Test
    void 허용하지_않는_형식이면_400을_반환한다() throws Exception {
        mockMvc.perform(post("/api/v1/inquiries/media/upload-url")
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"originalFileName":"memo.txt","contentType":"text/plain","fileSize":10,
                                 "purpose":"INQUIRY_ATTACHMENT"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 답변_첨부_용도는_회원에게_403을_반환한다() throws Exception {
        mockMvc.perform(post("/api/v1/inquiries/media/upload-url")
                        .headers(headers(BUYER_A))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"originalFileName":"a.png","contentType":"image/png","fileSize":10,
                                 "purpose":"INQUIRY_REPLY_ATTACHMENT"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void S3에_객체가_없으면_400을_반환한다() throws Exception {
        String uploadId = issueUpload(BUYER_A);
        when(inquiryMediaStorageClient.findObject(anyString())).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/v1/inquiries/media/{uploadId}/complete", uploadId)
                        .headers(headers(BUYER_A)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void S3_객체의_크기가_발급_내용과_다르면_422를_반환한다() throws Exception {
        String uploadId = issueUpload(BUYER_A);
        when(inquiryMediaStorageClient.findObject(anyString()))
                .thenReturn(Optional.of(new StoredObject(2048L, "image/png")));

        mockMvc.perform(post("/api/v1/inquiries/media/{uploadId}/complete", uploadId)
                        .headers(headers(BUYER_A)))
                .andExpect(status().is(422));
    }

    private String issueUpload(String userUuid) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/inquiries/media/upload-url")
                        .headers(headers(userUuid))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UPLOAD_BODY))
                .andExpect(status().isOk())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.data.uploadId");
    }

    private HttpHeaders headers(String accountId) {
        HttpHeaders headers = new HttpHeaders();
        headers.add(AuthHeaders.ACCOUNT_ID, accountId);
        headers.add(AuthHeaders.USER_ROLE, "MEMBER");
        return headers;
    }
}
