package com.learningplatform.backend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.persister.entity.AbstractEntityPersister;
import com.learningplatform.backend.category.model.Category;

/**
 * Verifies the MySQL profile starts all normal JPA, API and OAuth components.
 * H2 provides the in-memory datasource here; a MySQL integration environment
 * is additionally needed to validate the dialect and external DDL.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("mysql")
@Transactional
@TestPropertySource(properties = {
        "app.auth.google.enabled=true",
        "spring.security.oauth2.client.registration.google.client-id=test-client",
        "spring.security.oauth2.client.registration.google.client-secret=test-secret",
        "spring.datasource.url=jdbc:h2:mem:mysqlProfile;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        // The production MySQL profile initializes its connection with
        // SET time_zone, which is not a valid statement on H2.
        "spring.datasource.hikari.connection-init-sql=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.session.jdbc.initialize-schema=always"
})
class MySqlProfileIntegrationTest {

    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private EntityManagerFactory entityManagerFactory;

    @Test
    void preservesUppercaseTableNamesForMigratedMySqlSchema() {
        var sessionFactory = entityManagerFactory.unwrap(SessionFactoryImplementor.class);
        var persister = (AbstractEntityPersister) sessionFactory.getMappingMetamodel()
                .getEntityDescriptor(Category.class);
        assertEquals("CATEGORY", persister.getTableName());
    }

    @Test
    void loadsCatalogAndOAuthSecurityInMysqlProfile() throws Exception {
        jdbc.update("insert into CATEGORY (CODE, NAME, SORT_ORDER, IS_ACTIVE) values ('BACKEND','Backend',1,1)");

        mvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("BACKEND"));
        mvc.perform(get("/api/auth/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.googleLoginEnabled").value(true));
        mvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk());
    }
}
