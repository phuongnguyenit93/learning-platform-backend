package com.learningplatform.backend.shared.auth.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SecurityConfigRedirectTest {
    @Test
    void oracleUsesUnmarkedFrontendAndMysqlAddsDemoMode() {
        String frontend = "https://nguyendodinhphuong.name.vn/";
        String mysqlReturnUrl = SecurityConfig.appendQueryParam(frontend, "demoMode");
        assertEquals("https://nguyendodinhphuong.name.vn/?demoMode", mysqlReturnUrl);
        assertEquals("https://nguyendodinhphuong.name.vn/?demoMode&auth=error",
                SecurityConfig.appendQueryParam(mysqlReturnUrl, "auth=error"));
        assertEquals("https://nguyendodinhphuong.name.vn/?auth=error",
                SecurityConfig.appendQueryParam(frontend, "auth=error"));
    }
}
