package com.teamon5.livepick.inquiry.presentation.controller;

import com.jayway.jsonpath.JsonPath;
import com.msa.common.auth.AuthHeaders;
import com.teamon5.livepick.inquiry.application.client.InquiryMediaStorageClient;
import com.teamon5.livepick.inquiry.application.dto.StoredObject;
import com.teamon5.livepick.inquiry.domain.repository.InquiryMediaRepository;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class InquiryMediaDownloadApiTest {

    private static final String BUYER_A = "11111111-1111-1111-1111-111111111111";
    private static final String BUYER_B = "22222222-2222-2222-2222-222222222222";
    private static final String SELLER = "33333333-3333-3333-3333-333333333333";
    private static final String DOWNLOAD_URL = "https://s3.example.com/get-url";
    private static final String CONTENT = "LIVE PICK 고객센터에 문의드립니다. 내용 본문입니다.";
    private static final String UPLOAD_BODY = """
            {"originalFileName":"proof.png","contentType":"image/png","fileSize":1024,"purpose":"INQUIRY_ATTACHMENT"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InquiryMediaRepository inquiryMediaRepository;

    @MockitoBean
    private InquiryMediaStorageClient inquiryMediaStorageClient;

    @BeforeEach
    void stubStorage() {
        when(inquiryMediaStorageClient.presignUpload(anyString(), anyString(), any(Duration.class)))
                .thenReturn("https://s3.example.com/put-url");
        when(inquiryMediaStorageClient.presignDownload(anyString(), any(Duration.class)))
                .thenReturn(DOWNLOAD_URL);
        when(inquiryMediaStorageClient.findObject(anyString()))
                .thenReturn(Optional.of(new StoredObject(1024L, "image/png")));
    }

    @Test
    void 문의_작성자는_첨부를_302_리다이렉트로_열_수_있다() throws Exception {
        String mediaId = completedMedia(BUYER_A);
        createInquiryWithAttachment(BUYER_A, mediaId);

        mockMvc.perform(get("/api/v1/inquiries/media/{mediaId}", mediaId).headers(headers(BUYER_A, "MEMBER")))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", DOWNLOAD_URL));
    }

    @Test
    void 연결된_첨부를_다른_회원이_열면_403을_반환한다() throws Exception {
        String mediaId = completedMedia(BUYER_A);
        createInquiryWithAttachment(BUYER_A, mediaId);

        mockMvc.perform(get("/api/v1/inquiries/media/{mediaId}", mediaId).headers(headers(BUYER_B, "MEMBER")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("INQUIRY4032"));
    }

    @Test
    void 연결_전_첨부는_업로드한_본인만_열_수_있다() throws Exception {
        String mediaId = completedMedia(BUYER_A);

        mockMvc.perform(get("/api/v1/inquiries/media/{mediaId}", mediaId).headers(headers(BUYER_A, "MEMBER")))
                .andExpect(status().isFound());
        mockMvc.perform(get("/api/v1/inquiries/media/{mediaId}", mediaId).headers(headers(BUYER_B, "MEMBER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void 쇼핑몰_관리자는_연결된_첨부를_열_수_없다() throws Exception {
        String mediaId = completedMedia(BUYER_A);
        createInquiryWithAttachment(BUYER_A, mediaId);

        mockMvc.perform(get("/api/v1/inquiries/media/{mediaId}", mediaId).headers(headers(SELLER, "SELLER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void 업로드가_끝나지_않은_첨부는_404를_반환한다() throws Exception {
        MvcResult issued = mockMvc.perform(post("/api/v1/inquiries/media/upload-url")
                        .headers(headers(BUYER_A, "MEMBER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UPLOAD_BODY))
                .andExpect(status().isOk())
                .andReturn();
        String uploadId = JsonPath.read(issued.getResponse().getContentAsString(), "$.data.uploadId");
        // 업로드 URL 응답에는 mediaId가 없으므로 저장소에서 PENDING 미디어의 식별자를 찾는다
        String mediaUuid = inquiryMediaRepository.findByUploadId(uploadId).orElseThrow().getMediaUuid();

        mockMvc.perform(get("/api/v1/inquiries/media/{mediaId}", mediaUuid).headers(headers(BUYER_A, "MEMBER")))
                .andExpect(status().isNotFound());
    }

    @Test
    void 없는_첨부는_404를_반환한다() throws Exception {
        mockMvc.perform(get("/api/v1/inquiries/media/{mediaId}", "99999999-9999-9999-9999-999999999999")
                        .headers(headers(BUYER_A, "MEMBER")))
                .andExpect(status().isNotFound());
    }

    private String completedMedia(String uploaderUuid) throws Exception {
        MvcResult issued = mockMvc.perform(post("/api/v1/inquiries/media/upload-url")
                        .headers(headers(uploaderUuid, "MEMBER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UPLOAD_BODY))
                .andExpect(status().isOk())
                .andReturn();
        String uploadId = JsonPath.read(issued.getResponse().getContentAsString(), "$.data.uploadId");

        MvcResult completed = mockMvc.perform(post("/api/v1/inquiries/media/{uploadId}/complete", uploadId)
                        .headers(headers(uploaderUuid, "MEMBER")))
                .andExpect(status().isOk())
                .andReturn();
        return JsonPath.read(completed.getResponse().getContentAsString(), "$.data.mediaId");
    }

    private void createInquiryWithAttachment(String userUuid, String mediaId) throws Exception {
        mockMvc.perform(post("/api/v1/inquiries")
                        .headers(headers(userUuid, "MEMBER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"type":"USER","recipientType":"SYSTEM","title":"증빙 첨부 문의",
                                 "content":"%s","attachmentMediaIds":["%s"]}
                                """.formatted(CONTENT, mediaId)))
                .andExpect(status().isCreated());
    }

    private HttpHeaders headers(String accountId, String role) {
        HttpHeaders headers = new HttpHeaders();
        headers.add(AuthHeaders.ACCOUNT_ID, accountId);
        headers.add(AuthHeaders.USER_ROLE, role);
        return headers;
    }
}
