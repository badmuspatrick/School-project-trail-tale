package com.example.trailtales.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// MockMVC details used to send HTTP requests to controllers without the backend running
// https://docs.spring.io/spring-framework/reference/testing/mockmvc.html
@SpringBootTest
@AutoConfigureMockMvc
class WaymarkerSecurityTest {

    // Source used to understand and justify using field injection in JUnit tests
    // https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/fixture-di.html
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void shouldAllowGuestToViewWaymarkerById() throws Exception {
        Integer waymarkerId = jdbc.queryForObject(
                "SELECT id FROM waymarkers ORDER BY id LIMIT 1", Integer.class);
        mockMvc.perform(get("/waymarkers/" + waymarkerId)).andExpect(status().isOk())
                .andExpect(view().name("waymarker"))
                .andExpect(model().attribute("wasFound", false));
    }

    @Test
    void shouldAllowGuestToAccessTrailWaymarkerApi() throws Exception {
        mockMvc.perform(get("/api/trails/1/waymarkers")).andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldAllowGuestToAccessTrailDetailsPage() throws Exception {
        mockMvc.perform(get("/trail-details").param("id", "1"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldRedirectGuestWhenAccessingAccountPage() throws Exception {
        mockMvc.perform(get("/account")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void shouldNotContainAccessCode() throws Exception {
        mockMvc.perform(get("/api/trails/1/waymarkers")).andExpect(status().isOk())
                .andExpect(jsonPath("$").isNotEmpty())
                .andExpect(jsonPath("$[*].accessCode").isEmpty());
    }
}