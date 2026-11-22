package com.learningplatform.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import com.learningplatform.backend.shared.auth.model.AppRole;
import com.learningplatform.backend.shared.auth.model.AppUserRole;
import com.learningplatform.backend.shared.auth.repository.AppRoleRepository;
import com.learningplatform.backend.shared.auth.repository.AppUserRepository;
import com.learningplatform.backend.shared.auth.repository.AppUserRoleRepository;
import com.learningplatform.backend.shared.auth.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("oracle")
@Transactional
@TestPropertySource(properties = {
        "app.auth.google.enabled=true",
        "spring.security.oauth2.client.registration.google.client-id=test-client",
        "spring.security.oauth2.client.registration.google.client-secret=test-secret",
        "spring.datasource.url=jdbc:h2:mem:topicProgress;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.session.jdbc.initialize-schema=always"
})
class TopicModuleProgressIntegrationTest {

    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private AccountService accounts;
    @Autowired private AppRoleRepository roles;
    @Autowired private AppUserRepository users;
    @Autowired private AppUserRoleRepository userRoles;

    private long visibleTopicId;
    private long hiddenTopicId;

    @BeforeEach
    void setup() {
        AppRole admin = roles.save(new AppRole("ADMIN"));
        roles.save(new AppRole("USER"));
        accounts.recordGoogleLogin(user("topic-progress-admin"));
        accounts.recordGoogleLogin(user("topic-progress-user"));
        userRoles.save(new AppUserRole(users.findByGoogleSub("topic-progress-admin").orElseThrow(), admin));

        jdbc.update("insert into LANGUAGE(CODE,NAME,IS_ACTIVE) values ('vi','Vietnamese',1)");
        jdbc.update("insert into CATEGORY(CODE,NAME,SORT_ORDER,IS_ACTIVE) values ('SECURITY','Security',1,1)");
        long categoryId = id("select ID from CATEGORY where CODE='SECURITY'");
        jdbc.update("insert into TOPIC(CATEGORY_ID,CODE,SLUG,NAME,STATUS,SORT_ORDER) values (?,'AUTH','authentication','Authentication','AVAILABLE',1)", categoryId);
        jdbc.update("insert into TOPIC(CATEGORY_ID,CODE,SLUG,NAME,STATUS,SORT_ORDER) values (?,'SECRET','secret','Secret','HIDDEN',2)", categoryId);
        visibleTopicId = id("select ID from TOPIC where CODE='AUTH'");
        hiddenTopicId = id("select ID from TOPIC where CODE='SECRET'");
        jdbc.update("insert into TOPIC_GROUP(TOPIC_ID,GROUP_NAME,SLUG,SORT_ORDER,IS_ACTIVE) values (?,'Auth group','auth-group',1,1)", visibleTopicId);
        long groupId = id("select ID from TOPIC_GROUP where SLUG='auth-group'");

        long complete = module("SECURITY_COMPLETE", "security-complete", 1);
        long partial = module("SECURITY_PARTIAL", "security-partial", 1);
        long emptyMenu = module("SECURITY_MENU_ONLY", "security-menu-only", 1);
        long notStarted = module("SECURITY_NOT_STARTED", "security-not-started", 1);
        long inactive = module("SECURITY_INACTIVE", "security-inactive", 0);
        long hidden = module("SECURITY_HIDDEN", "security-hidden", 1);
        direct(complete, visibleTopicId);
        grouped(partial, groupId);
        grouped(emptyMenu, groupId);
        direct(notStarted, visibleTopicId);
        direct(inactive, visibleTopicId);
        direct(hidden, hiddenTopicId);

        long chapterComplete = chapter(complete, "complete-chapter");
        section(chapterComplete, "first", true, "# First");
        section(chapterComplete, "second", true, "# Second");
        long chapterPartial = chapter(partial, "partial-chapter");
        section(chapterPartial, "written", true, "# Written");
        section(chapterPartial, "missing", true, null);
        chapter(emptyMenu, "empty-chapter"); // Menu exists, but has no Section yet.
    }

    @Test
    void publicReceivesOnlyCountsForVisibleTopicsAndAdminGetsFullBreakdown() throws Exception {
        mvc.perform(get("/api/v1/topics/progress"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].topicId").value(visibleTopicId))
                .andExpect(jsonPath("$[0].totalModules").value(4))
                .andExpect(jsonPath("$[0].completedModules").value(1))
                .andExpect(jsonPath("$[0].partialModules").doesNotExist())
                .andExpect(jsonPath("$[0].notStartedModules").doesNotExist());

        mvc.perform(get("/api/admin/topics/progress"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/topics/progress").with(oidcLogin().idToken(t -> t.subject("topic-progress-user"))))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/topics/progress").with(oidcLogin().idToken(t -> t.subject("topic-progress-admin"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].topicId").value(visibleTopicId))
                .andExpect(jsonPath("$[0].totalModules").value(4))
                .andExpect(jsonPath("$[0].completedModules").value(1))
                .andExpect(jsonPath("$[0].partialModules").value(2))
                .andExpect(jsonPath("$[0].notStartedModules").value(1))
                .andExpect(jsonPath("$[1].topicId").value(hiddenTopicId))
                .andExpect(jsonPath("$[1].notStartedModules").value(1));
    }

    @Test
    void incompleteDetailsAreAdminOnlyAndUseServiceNameNotMarkdown() throws Exception {
        String endpoint = "/api/admin/topics/" + visibleTopicId + "/module-progress?status=";
        mvc.perform(get(endpoint + "PARTIAL")).andExpect(status().isUnauthorized());
        mvc.perform(get(endpoint + "PARTIAL").with(oidcLogin().idToken(t -> t.subject("topic-progress-user"))))
                .andExpect(status().isForbidden());

        var admin = oidcLogin().idToken(t -> t.subject("topic-progress-admin"));
        mvc.perform(get(endpoint + "PARTIAL").with(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("SECURITY_MENU_ONLY"))
                .andExpect(jsonPath("$[1]").value("SECURITY_PARTIAL"))
                .andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get(endpoint + "NOT_STARTED").with(oidcLogin().idToken(t -> t.subject("topic-progress-admin"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("SECURITY_NOT_STARTED"))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get(endpoint + "COMPLETE").with(oidcLogin().idToken(t -> t.subject("topic-progress-admin"))))
                .andExpect(status().isBadRequest());
        assertEquals(0, jdbc.queryForObject("select count(*) from MODULE_KNOWLEDGE_LANGUAGE where STATUS <> 'WRITTEN'", Integer.class));
    }

    private long id(String sql) { return jdbc.queryForObject(sql, Long.class); }

    private long module(String service, String slug, int active) {
        jdbc.update("insert into MODULE(SERVICE_NAME,SLUG,NAME,IS_ACTIVE) values (?,?,?,?)", service, slug, service, active);
        return jdbc.queryForObject("select ID from MODULE where SERVICE_NAME=?", Long.class, service);
    }

    private void direct(long moduleId, long topicId) {
        jdbc.update("insert into TOPIC_GROUP_MODULE(MODULE_ID,TOPIC_ID,SORT_ORDER,IS_ACTIVE) values (?,?,1,1)", moduleId, topicId);
    }

    private void grouped(long moduleId, long groupId) {
        jdbc.update("insert into TOPIC_GROUP_MODULE(MODULE_ID,GROUP_ID,SORT_ORDER,IS_ACTIVE) values (?,?,1,1)", moduleId, groupId);
    }

    private long chapter(long moduleId, String slug) {
        jdbc.update("insert into MODULE_MENU(MODULE_ID,NODE_TYPE,SLUG,SORT_ORDER,IS_ACTIVE) values (?,'CHAPTER',?,1,1)", moduleId, slug);
        return jdbc.queryForObject("select ID from MODULE_MENU where MODULE_ID=? and SLUG=?", Long.class, moduleId, slug);
    }

    private void section(long chapterId, String slug, boolean validDifficulty, String markdown) {
        jdbc.update("insert into MODULE_MENU(MENU_PARENT_ID,MENU_PARENT_TYPE,NODE_TYPE,SLUG,SORT_ORDER,IS_ACTIVE) values (?,'CHAPTER','SECTION',?,1,1)", chapterId, slug);
        long sectionId = jdbc.queryForObject("select ID from MODULE_MENU where MENU_PARENT_ID=? and SLUG=?", Long.class, chapterId, slug);
        jdbc.update("insert into MODULE_KNOWLEDGE(MENU_ID,MENU_NODE_TYPE,DIFFICULT,IS_ACTIVE) values (?,'SECTION',?,1)", sectionId, validDifficulty ? "BASIC" : null);
        long knowledgeId = jdbc.queryForObject("select ID from MODULE_KNOWLEDGE where MENU_ID=?", Long.class, sectionId);
        jdbc.update("insert into MODULE_KNOWLEDGE_LANGUAGE(KNOWLEDGE_ID,LANGUAGE_CODE,CONTENT,STATUS) values (?,'vi',?,'WRITTEN')", knowledgeId, markdown);
    }

    private static DefaultOidcUser user(String subject) {
        var claims = Map.<String, Object>of("sub", subject, "email", subject + "@gmail.com", "email_verified", true, "name", subject);
        return new DefaultOidcUser(List.of(new SimpleGrantedAuthority("OIDC_USER")),
                new OidcIdToken("token", Instant.now(), Instant.now().plusSeconds(3600), claims));
    }
}
