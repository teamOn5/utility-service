package com.teamon5.livepick.category.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CategoryAdminRuleTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void 같은_이름으로_등록하면_409를_반환한다() throws Exception {
        등록("패션").andExpect(status().isCreated());

        등록("패션")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CATEGORY4090"));
    }

    @Test
    void 다른_카테고리의_이름으로는_수정할_수_없고_자기_이름은_유지할_수_있다() throws Exception {
        등록("패션").andExpect(status().isCreated());
        String categoryUuid = uuid(등록("식품"));

        수정(categoryUuid, "패션", 1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CATEGORY4090"));

        수정(categoryUuid, "식품", 5)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.displayOrder").value(5));
    }

    @Test
    void 수정과_상태_변경_응답에는_갱신된_version이_담긴다() throws Exception {
        String categoryUuid = uuid(등록("디지털"));

        수정(categoryUuid, "가전", 1)
                .andExpect(jsonPath("$.data.version").value(1));

        mockMvc.perform(patch("/api/v1/admin/categories/{categoryUuid}/status", categoryUuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"INACTIVE"}
                                """))
                .andExpect(jsonPath("$.data.version").value(2));
    }

    private ResultActions 등록(String categoryName) throws Exception {
        return mockMvc.perform(post("/api/v1/admin/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body(categoryName, 1)));
    }

    private ResultActions 수정(String categoryUuid, String categoryName, int displayOrder) throws Exception {
        return mockMvc.perform(put("/api/v1/admin/categories/{categoryUuid}", categoryUuid)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body(categoryName, displayOrder)));
    }

    private String body(String categoryName, int displayOrder) {
        return """
                {"categoryName":"%s","displayOrder":%d}
                """.formatted(categoryName, displayOrder);
    }

    private String uuid(ResultActions created) throws Exception {
        return JsonPath.read(created.andReturn().getResponse().getContentAsString(), "$.data.categoryUuid");
    }
}
