package com.example.trailtales.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class WaymarkerCollectionSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    // Verify unauthed users cannot access the collection endpoint
    @Test
    void unauthenticatedUserCannotAccessCollectedWaymarkers()
        throws Exception {

        mockMvc.perform(get("/api/me/collected-waymarkers"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

    }

    // CHATGPT used to discover WithMockUser
    // Prompt: How would I write a test in Spring Boot that can test that a user cannot access
    //... another user's endpoint - for example /api/x/collected-waymarkers.
    @Test
    @WithMockUser(roles = "USER")
    void userCannotAccessAnotherUsersCollection() throws Exception {

        mockMvc.perform(get("/api/2/collected-waymarkers"))
                .andExpect(status().isNotFound());
    }
}
