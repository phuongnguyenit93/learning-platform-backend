package com.learningplatform.backend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("mysql")
@Transactional
@TestPropertySource(properties = {
        "app.auth.google.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:practiceApiTest;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.hikari.connection-init-sql=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ModulePracticeApiIntegrationTest {

    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate jdbc;

    @BeforeEach
    void seedVisibleModuleAndPractice() {
        jdbc.update("insert into LANGUAGE (CODE, NAME, IS_ACTIVE) values ('vi', 'Vietnamese', 1)");
        jdbc.update("insert into CATEGORY (ID, CODE, NAME, SORT_ORDER, IS_ACTIVE) values (1, 'BUSINESS', 'Business', 1, 1)");
        jdbc.update("insert into TOPIC (ID, CATEGORY_ID, CODE, SLUG, NAME, STATUS, SORT_ORDER) "
                + "values (1, 1, 'BA', 'business-analysis', 'Business Analysis', 'AVAILABLE', 1)");
        jdbc.update("insert into MODULE (ID, SERVICE_NAME, SLUG, NAME, IS_ACTIVE) "
                + "values (20, 'BUSINESS_ANALYSIS', 'business-analysis', 'Business Analysis', 1)");
        jdbc.update("insert into TOPIC_GROUP_MODULE (ID, GROUP_ID, TOPIC_ID, MODULE_ID, SORT_ORDER, IS_ACTIVE) "
                + "values (1, null, 1, 20, 1, 1)");

        jdbc.update("insert into MODULE_MENU (ID, MODULE_ID, MENU_PARENT_ID, NODE_TYPE, MENU_PARENT_TYPE, SLUG, SORT_ORDER, IS_ACTIVE) "
                + "values (200, 20, null, 'CHAPTER', null, 'sql-reconciliation', 0, 1)");
        jdbc.update("insert into MODULE_MENU (ID, MODULE_ID, MENU_PARENT_ID, NODE_TYPE, MENU_PARENT_TYPE, SLUG, SORT_ORDER, IS_ACTIVE) "
                + "values (201, null, 200, 'SECTION', 'CHAPTER', 'sql-reconciliation-001', 0, 1)");
        jdbc.update("insert into MODULE_MENU_LANGUAGE (MENU_ID, LANGUAGE_CODE, TITLE) values (200, 'vi', 'SQL đối soát nghiệp vụ')");
        jdbc.update("insert into MODULE_MENU_LANGUAGE (MENU_ID, LANGUAGE_CODE, TITLE) values (201, 'vi', 'Đối soát giao dịch bị lặp')");

        jdbc.update("insert into MODULE_PRACTICE (ID, MODULE_ID, PRACTICE_KEY, SORT_ORDER, IS_ACTIVE) "
                + "values (1, 20, 'doi-soat-sql', 0, 1)");
        jdbc.update("insert into MODULE_PRACTICE_LANGUAGE (PRACTICE_ID, LANGUAGE_CODE, TITLE, CONTENT) "
                + "values (1, 'vi', 'Đối soát giao dịch ngày 30/06', '# Đối soát giao dịch ngày 30/06\n\nNội dung bài tập.')");
        jdbc.update("insert into MODULE_PRACTICE_RELATED_MENU (PRACTICE_ID, MENU_ID, MENU_NODE_TYPE, SORT_ORDER) "
                + "values (1, 200, 'CHAPTER', 0)");
        jdbc.update("insert into MODULE_PRACTICE_RELATED_MENU (PRACTICE_ID, MENU_ID, MENU_NODE_TYPE, SORT_ORDER) "
                + "values (1, 201, 'SECTION', 1)");
    }

    @Test
    void servesPracticeListAndDetailWithChapterAndSectionTargets() throws Exception {
        mvc.perform(get("/api/v1/modules/business-analysis/practice").param("lang", "vi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("business-analysis"))
                .andExpect(jsonPath("$.language").value("vi"))
                .andExpect(jsonPath("$.practices.length()").value(1))
                .andExpect(jsonPath("$.practices[0].practiceKey").value("doi-soat-sql"))
                .andExpect(jsonPath("$.practices[0].title").value("Đối soát giao dịch ngày 30/06"))
                .andExpect(jsonPath("$.practices[0].relatedMenus.length()").value(2))
                .andExpect(jsonPath("$.practices[0].relatedMenus[0].nodeType").value("CHAPTER"))
                .andExpect(jsonPath("$.practices[0].relatedMenus[0].chapterSlug").value("sql-reconciliation"))
                .andExpect(jsonPath("$.practices[0].relatedMenus[0].sectionSlug").isEmpty())
                .andExpect(jsonPath("$.practices[0].relatedMenus[1].nodeType").value("SECTION"))
                .andExpect(jsonPath("$.practices[0].relatedMenus[1].sectionSlug").value("sql-reconciliation-001"));

        mvc.perform(get("/api/v1/modules/business-analysis/practice/doi-soat-sql").param("lang", "vi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.practiceKey").value("doi-soat-sql"))
                .andExpect(jsonPath("$.content").value("# Đối soát giao dịch ngày 30/06\n\nNội dung bài tập."))
                .andExpect(jsonPath("$.relatedMenus[1].sectionTitle").value("Đối soát giao dịch bị lặp"));
    }

    @Test
    void returns404ForMissingLocaleOrKeyAnd400ForInvalidLang() throws Exception {
        mvc.perform(get("/api/v1/modules/business-analysis/practice").param("lang", "en"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/modules/business-analysis/practice/missing-key").param("lang", "vi"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/modules/business-analysis/practice").param("lang", "   "))
                .andExpect(status().isBadRequest());
    }
}
