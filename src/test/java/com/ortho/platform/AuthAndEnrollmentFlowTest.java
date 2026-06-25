package com.ortho.platform;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/** End-to-end web tests: auth, RBAC gating, the no-ID encapsulation rule, and content gating. */
@SpringBootTest
@AutoConfigureMockMvc
class AuthAndEnrollmentFlowTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private static final String ADMIN_LOGIN =
            "{\"email\":\"admin@ortho.local\",\"password\":\"ChangeMe123!\"}";

    @Test
    void register_then_access_me_and_never_leak_internal_id() throws Exception {
        String register =
                "{\"email\":\"member1@ortho.local\",\"password\":\"password123\","
                        + "\"firstName\":\"Mary\",\"lastName\":\"Member\"}";

        MvcResult result =
                mockMvc.perform(
                                post("/api/auth/register")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(register))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.accessToken").isNotEmpty())
                        .andExpect(jsonPath("$.user.id").isString())
                        .andReturn();

        // Encapsulation: response must not expose a numeric internal id.
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        org.junit.jupiter.api.Assertions.assertFalse(
                body.path("user").has("internalId"), "must not expose internal id");

        String token = body.path("accessToken").asText();
        mockMvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("member1@ortho.local"))
                .andExpect(jsonPath("$.roles[0]").value("MEMBER"));
    }

    @Test
    void protected_endpoint_requires_authentication() throws Exception {
        mockMvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void member_cannot_create_course_but_admin_can() throws Exception {
        // A freshly registered member is forbidden from instructor-only mutation.
        String register =
                "{\"email\":\"member2@ortho.local\",\"password\":\"password123\","
                        + "\"firstName\":\"Max\",\"lastName\":\"Member\"}";
        String memberToken =
                tokenFrom(
                        mockMvc.perform(
                                        post("/api/auth/register")
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(register))
                                .andExpect(status().isCreated())
                                .andReturn());

        String course =
                "{\"title\":\"Intro\",\"slug\":\"intro-x\",\"accessType\":\"PUBLIC\"}";
        mockMvc.perform(
                        post("/api/courses")
                                .header("Authorization", "Bearer " + memberToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(course))
                .andExpect(status().isForbidden());

        // The bootstrap admin can create it.
        String adminToken =
                tokenFrom(
                        mockMvc.perform(
                                        post("/api/auth/login")
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(ADMIN_LOGIN))
                                .andExpect(status().isOk())
                                .andReturn());

        mockMvc.perform(
                        post("/api/courses")
                                .header("Authorization", "Bearer " + adminToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(course))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isString())
                .andExpect(jsonPath("$.slug").value("intro-x"));
    }

    private String tokenFrom(MvcResult result) throws Exception {
        return objectMapper
                .readTree(result.getResponse().getContentAsString())
                .path("accessToken")
                .asText();
    }
}
