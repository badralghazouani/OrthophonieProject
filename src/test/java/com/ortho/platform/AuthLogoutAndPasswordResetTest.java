package com.ortho.platform;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ortho.platform.auth.reset.PasswordResetNotifier;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.util.UriComponentsBuilder;

/** End-to-end web tests for logout (token revocation) and the forgot / reset password flow. */
@SpringBootTest
@AutoConfigureMockMvc
class AuthLogoutAndPasswordResetTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private PasswordResetNotifier notifier;

    @Test
    void logout_revokes_the_token_but_not_new_sessions() throws Exception {
        String token = register("logout1@ortho.local", "password123");
        me(token).andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        me(token).andExpect(status().isUnauthorized());

        // Logging out is idempotent and a fresh login still works.
        mockMvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        me(login("logout1@ortho.local", "password123").andReturnToken()).andExpect(status().isOk());
    }

    @Test
    void logout_only_revokes_the_token_it_was_called_with() throws Exception {
        String first = register("logout2@ortho.local", "password123");
        String second = login("logout2@ortho.local", "password123").andReturnToken();

        mockMvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + first))
                .andExpect(status().isNoContent());

        me(first).andExpect(status().isUnauthorized());
        me(second).andExpect(status().isOk());
    }

    @Test
    void logout_without_or_with_garbage_token_is_a_no_op() throws Exception {
        mockMvc.perform(post("/api/auth/logout")).andExpect(status().isNoContent());
        mockMvc.perform(post("/api/auth/logout").header("Authorization", "Bearer not-a-jwt"))
                .andExpect(status().isNoContent());
    }

    @Test
    void forgot_password_does_not_reveal_unknown_emails() throws Exception {
        forgot("nobody@ortho.local").andExpect(status().isAccepted());
        verify(notifier, never()).sendResetLink(anyString(), anyString(), anyString());
    }

    @Test
    void full_reset_flow_changes_password_and_signs_out_everywhere() throws Exception {
        String oldToken = register("reset1@ortho.local", "oldPassword1");

        forgot("Reset1@Ortho.local").andExpect(status().isAccepted());
        String resetToken = capturedResetToken("reset1@ortho.local");

        reset(resetToken, "newPassword1").andExpect(status().isNoContent());

        // Every JWT issued before the reset stops working.
        me(oldToken).andExpect(status().isUnauthorized());
        // Old password is rejected, new one is accepted.
        login("reset1@ortho.local", "oldPassword1").actions.andExpect(status().isUnauthorized());
        me(login("reset1@ortho.local", "newPassword1").andReturnToken()).andExpect(status().isOk());
        // The link is single-use.
        reset(resetToken, "anotherPass1")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid or expired reset token"));
    }

    @Test
    void requesting_a_new_link_invalidates_the_previous_one() throws Exception {
        register("reset2@ortho.local", "oldPassword1");

        forgot("reset2@ortho.local").andExpect(status().isAccepted());
        String firstLinkToken = capturedResetToken("reset2@ortho.local");
        Mockito.clearInvocations(notifier);
        forgot("reset2@ortho.local").andExpect(status().isAccepted());
        String secondLinkToken = capturedResetToken("reset2@ortho.local");

        reset(firstLinkToken, "newPassword1").andExpect(status().isBadRequest());
        reset(secondLinkToken, "newPassword1").andExpect(status().isNoContent());
    }

    @Test
    void reset_rejects_unknown_token_and_weak_password() throws Exception {
        reset("does-not-exist", "newPassword1").andExpect(status().isBadRequest());
        reset("whatever", "short").andExpect(status().isBadRequest());
    }

    // --- helpers -------------------------------------------------------------------------------

    private String register(String email, String password) throws Exception {
        String body =
                objectMapper.writeValueAsString(
                        Map.of(
                                "email", email,
                                "password", password,
                                "firstName", "Test",
                                "lastName", "User"));
        String json =
                mockMvc.perform(
                                post("/api/auth/register")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(body))
                        .andExpect(status().isCreated())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        return objectMapper.readTree(json).path("accessToken").asText();
    }

    private LoginResult login(String email, String password) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("email", email, "password", password));
        return new LoginResult(
                mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)));
    }

    private ResultActions me(String token) throws Exception {
        return mockMvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token));
    }

    private ResultActions forgot(String email) throws Exception {
        return mockMvc.perform(
                post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email))));
    }

    private ResultActions reset(String token, String newPassword) throws Exception {
        return mockMvc.perform(
                post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                objectMapper.writeValueAsString(
                                        Map.of("token", token, "newPassword", newPassword))));
    }

    private String capturedResetToken(String email) {
        ArgumentCaptor<String> link = ArgumentCaptor.forClass(String.class);
        verify(notifier).sendResetLink(eq(email), anyString(), link.capture());
        assertThat(link.getValue()).startsWith("http://localhost:4200/reset-password?token=");
        return UriComponentsBuilder.fromUriString(link.getValue())
                .build()
                .getQueryParams()
                .getFirst("token");
    }

    private final class LoginResult {
        private final ResultActions actions;

        private LoginResult(ResultActions actions) {
            this.actions = actions;
        }

        private String andReturnToken() throws Exception {
            String json =
                    actions.andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
            return objectMapper.readTree(json).path("accessToken").asText();
        }
    }
}
