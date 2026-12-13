package com.teamon5.livepick.category.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CategoryApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void 관리자_등록은_최상위_활성_카테고리를_만들고_유저가_조회한다() throws Exception {
        String categoryUuid = 관리자_등록("패션", 1);

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("COMMON2000"))
                .andExpect(jsonPath("$.data[0].categoryUuid").value(categoryUuid))
                .andExpect(jsonPath("$.data[0].categoryName").value("패션"))
                .andExpect(jsonPath("$.data[0].status").value("ACTIVE"));

        mockMvc.perform(get("/api/v1/categories/{categoryUuid}", categoryUuid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.depth").value(1))
                .andExpect(jsonPath("$.data.parentCategoryId").value(nullValue()));
    }

    @Test
    void 숨긴_카테고리는_유저에게_없고_관리자는_조회한다() throws Exception {
        String categoryUuid = 관리자_등록("디지털", 0);

        mockMvc.perform(patch("/api/v1/admin/categories/{categoryUuid}/status", categoryUuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"INACTIVE"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));

        mockMvc.perform(get("/api/v1/categories/{categoryUuid}", categoryUuid))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CATEGORY4040"));

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());

        mockMvc.perform(get("/api/v1/admin/categories/{categoryUuid}", categoryUuid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));
    }

    @Test
    void 관리자는_이름을_수정하고_삭제하면_유저_조회에서_사라진다() throws Exception {
        String categoryUuid = 관리자_등록("식품", 2);

        mockMvc.perform(put("/api/v1/admin/categories/{categoryUuid}", categoryUuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoryName":"신선식품","displayOrder":3}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.categoryName").value("신선식품"))
                .andExpect(jsonPath("$.data.displayOrder").value(3))
                .andExpect(jsonPath("$.data.categoryUuid").value(categoryUuid));

        mockMvc.perform(delete("/api/v1/admin/categories/{categoryUuid}", categoryUuid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("COMMON2000"));

        mockMvc.perform(get("/api/v1/categories/{categoryUuid}", categoryUuid))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CATEGORY4040"));

        mockMvc.perform(get("/api/v1/admin/categories/{categoryUuid}", categoryUuid))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CATEGORY4040"));
    }

    private String 관리자_등록(String categoryName, int displayOrder) throws Exception {
        String body = """
                {"categoryName":"%s","displayOrder":%d}
                """.formatted(categoryName, displayOrder);
        String response = mockMvc.perform(post("/api/v1/admin/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("COMMON2010"))
                .andExpect(jsonPath("$.data.categoryName").value(categoryName))
                .andExpect(jsonPath("$.data.depth").value(1))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(response, "$.data.categoryUuid");
    }
}
