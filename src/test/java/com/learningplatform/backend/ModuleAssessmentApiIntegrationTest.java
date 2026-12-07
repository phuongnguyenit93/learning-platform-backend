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
        "spring.datasource.url=jdbc:h2:mem:assessmentApiTest;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.hikari.connection-init-sql=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ModuleAssessmentApiIntegrationTest {

    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate jdbc;

    @BeforeEach
    void seedVisibleModuleAndAssessments() {
        jdbc.update("insert into LANGUAGE (CODE, NAME, IS_ACTIVE) values ('vi', 'Vietnamese', 1)");
        jdbc.update("insert into CATEGORY (ID, CODE, NAME, SORT_ORDER, IS_ACTIVE) values (1, 'DEVOPS', 'DevOps', 1, 1)");
        jdbc.update("insert into TOPIC (ID, CATEGORY_ID, CODE, SLUG, NAME, STATUS, SORT_ORDER) "
                + "values (1, 1, 'CICD', 'ci-cd', 'CI/CD', 'AVAILABLE', 1)");
        jdbc.update("insert into MODULE (ID, SERVICE_NAME, SLUG, NAME, IS_ACTIVE) "
                + "values (10, 'JENKINS', 'jenkins', 'Jenkins', 1)");
        jdbc.update("insert into TOPIC_GROUP_MODULE (ID, GROUP_ID, TOPIC_ID, MODULE_ID, SORT_ORDER, IS_ACTIVE) "
                + "values (1, null, 1, 10, 1, 1)");

        // Knowledge menu chapter + section for FK-backed relatedLessons
        jdbc.update("insert into MODULE_MENU (ID, MODULE_ID, MENU_PARENT_ID, NODE_TYPE, MENU_PARENT_TYPE, SLUG, SORT_ORDER, IS_ACTIVE) "
                + "values (100, 10, null, 'CHAPTER', null, 'overview', 0, 1)");
        jdbc.update("insert into MODULE_MENU (ID, MODULE_ID, MENU_PARENT_ID, NODE_TYPE, MENU_PARENT_TYPE, SLUG, SORT_ORDER, IS_ACTIVE) "
                + "values (101, null, 100, 'SECTION', 'CHAPTER', 'overview-001', 0, 1)");
        jdbc.update("insert into MODULE_MENU_LANGUAGE (MENU_ID, LANGUAGE_CODE, TITLE) values (100, 'vi', 'Tổng quan')");
        jdbc.update("insert into MODULE_MENU_LANGUAGE (MENU_ID, LANGUAGE_CODE, TITLE) values (101, 'vi', 'Kiến trúc Controller-Agent')");

        // Quiz
        jdbc.update("insert into MODULE_QUIZ_GROUP (ID, MODULE_ID, GROUP_NO, SORT_ORDER, IS_ACTIVE) values (1, 10, 1, 0, 1)");
        jdbc.update("insert into MODULE_QUIZ_GROUP_LANGUAGE (GROUP_ID, LANGUAGE_CODE, GROUP_NAME) values (1, 'vi', 'Kiến trúc cơ bản')");
        jdbc.update("insert into MODULE_QUIZ (ID, GROUP_ID, ITEM_INDEX, CORRECT_ANSWER_ID, SORT_ORDER, IS_ACTIVE) values (1, 1, 0, 'B', 0, 1)");
        jdbc.update("insert into MODULE_QUIZ_LANGUAGE (QUIZ_ID, LANGUAGE_CODE, QUESTION) values (1, 'vi', 'Vai trò của Agent là gì?')");
        jdbc.update("insert into MODULE_QUIZ_OPTION_LANGUAGE (QUIZ_ID, OPTION_ID, LANGUAGE_CODE, ANSWER_TEXT, EXPLANATION) values (1, 'A', 'vi', 'Quản lý UI', 'Sai')");
        jdbc.update("insert into MODULE_QUIZ_OPTION_LANGUAGE (QUIZ_ID, OPTION_ID, LANGUAGE_CODE, ANSWER_TEXT, EXPLANATION) values (1, 'B', 'vi', 'Thực thi build', 'Đúng')");
        jdbc.update("insert into MODULE_QUIZ_OPTION_LANGUAGE (QUIZ_ID, OPTION_ID, LANGUAGE_CODE, ANSWER_TEXT, EXPLANATION) values (1, 'C', 'vi', 'Lưu secret', 'Sai')");
        jdbc.update("insert into MODULE_QUIZ_OPTION_LANGUAGE (QUIZ_ID, OPTION_ID, LANGUAGE_CODE, ANSWER_TEXT, EXPLANATION) values (1, 'D', 'vi', 'Chạy DNS', 'Sai')");
        jdbc.update("insert into MODULE_QUIZ_RELATED_MENU (QUIZ_ID, MENU_ID, MENU_NODE_TYPE, SORT_ORDER) values (1, 101, 'SECTION', 0)");

        // Interview
        jdbc.update("insert into MODULE_INTERVIEW_GROUP (ID, MODULE_ID, GROUP_NO, SORT_ORDER, IS_ACTIVE) values (1, 10, 1, 0, 1)");
        jdbc.update("insert into MODULE_INTERVIEW_GROUP_LANG (GROUP_ID, LANGUAGE_CODE, GROUP_NAME) values (1, 'vi', 'Phỏng vấn Pipeline')");
        jdbc.update("insert into MODULE_INTERVIEW (ID, GROUP_ID, ITEM_INDEX, SORT_ORDER, IS_ACTIVE) values (1, 1, 0, 0, 1)");
        jdbc.update("insert into MODULE_INTERVIEW_LANGUAGE (INTERVIEW_ID, LANGUAGE_CODE, QUESTION, KNOWLEDGE, ANSWER) "
                + "values (1, 'vi', 'Declarative vs Scripted?', 'Jenkinsfile DSL', '**Trả lời:** Declarative có cấu trúc chặt.')");
        jdbc.update("insert into MODULE_INTERVIEW_RELATED_MENU (INTERVIEW_ID, MENU_ID, MENU_NODE_TYPE, SORT_ORDER) values (1, 101, 'SECTION', 0)");

        // Case Study
        jdbc.update("insert into MODULE_CASESTUDY_GROUP (ID, MODULE_ID, GROUP_NO, SORT_ORDER, IS_ACTIVE) values (1, 10, 1, 0, 1)");
        jdbc.update("insert into MODULE_CASESTUDY_GROUP_LANG (GROUP_ID, LANGUAGE_CODE, GROUP_NAME) values (1, 'vi', 'Sự cố Production')");
        jdbc.update("insert into MODULE_CASESTUDY (ID, GROUP_ID, ITEM_INDEX, SORT_ORDER, IS_ACTIVE) values (1, 1, 0, 0, 1)");
        jdbc.update("insert into MODULE_CASESTUDY_LANGUAGE (CASESTUDY_ID, LANGUAGE_CODE, SITUATION, RESOLVE, KNOWLEDGE, ANSWER) "
                + "values (1, 'vi', 'Build xếp hàng lâu', 'Đặt numExecutors=0 trên controller', 'Controller-Agent isolation', '### Phân tích chi tiết')");
        jdbc.update("insert into MODULE_CASESTUDY_RELATED_MENU (CASESTUDY_ID, MENU_ID, MENU_NODE_TYPE, SORT_ORDER) values (1, 101, 'SECTION', 0)");
    }

    @Test
    void servesQuizGroupsAndDetailWithRelatedLessons() throws Exception {
        mvc.perform(get("/api/v1/modules/jenkins/quiz/groups").param("lang", "vi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("jenkins"))
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.groups[0].groupNo").value(1))
                .andExpect(jsonPath("$.groups[0].groupName").value("Kiến trúc cơ bản"))
                .andExpect(jsonPath("$.groups[0].itemCount").value(1));

        mvc.perform(get("/api/v1/modules/jenkins/quiz/groups/1").param("lang", "vi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questions[0].correctAnswerId").value("B"))
                .andExpect(jsonPath("$.questions[0].answers.length()").value(4))
                .andExpect(jsonPath("$.questions[0].relatedLessons[0].chapterSlug").value("overview"))
                .andExpect(jsonPath("$.questions[0].relatedLessons[0].sectionSlug").value("overview-001"));
    }

    @Test
    void servesInterviewGroupsAndDetailWithKnowledgeAndRelatedLessons() throws Exception {
        mvc.perform(get("/api/v1/modules/jenkins/interview/groups").param("lang", "vi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.groups[0].groupName").value("Phỏng vấn Pipeline"));

        mvc.perform(get("/api/v1/modules/jenkins/interview/groups/1").param("lang", "vi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questions[0].knowledge").value("Jenkinsfile DSL"))
                .andExpect(jsonPath("$.questions[0].relatedLessons[0].sectionTitle").value("Kiến trúc Controller-Agent"));
    }

    @Test
    void servesCaseStudyGroupsAndDetailWithRelatedLessons() throws Exception {
        mvc.perform(get("/api/v1/modules/jenkins/casestudy/groups").param("lang", "vi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.groups[0].groupName").value("Sự cố Production"));

        mvc.perform(get("/api/v1/modules/jenkins/casestudy/groups/1").param("lang", "vi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cases[0].situation").value("Build xếp hàng lâu"))
                .andExpect(jsonPath("$.cases[0].answer").value("### Phân tích chi tiết"))
                .andExpect(jsonPath("$.cases[0].relatedLessons[0].chapterSlug").value("overview"));
    }

    @Test
    void returns404ForMissingLocaleAnd400ForInvalidGroup() throws Exception {
        mvc.perform(get("/api/v1/modules/jenkins/quiz/groups").param("lang", "en"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/modules/jenkins/quiz/groups/0").param("lang", "vi"))
                .andExpect(status().isBadRequest());
    }
}
