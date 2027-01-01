package com.fintech.loanportal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fintech.loanportal.entity.User;
import com.fintech.loanportal.support.IntegrationTest;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

class AccountSecurityTest extends IntegrationTest {

    @Test
    void registrationSignsInAndNeverReturnsThePassword() throws Exception {
        String email = uniqueEmail();
        var result = mvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(registration(email.toUpperCase()))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.admin").value(false))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andReturn();

        assertThat(result.getResponse().getHeaders("Set-Cookie"))
                .anySatisfy(cookie -> assertThat(cookie)
                        .contains("loanme_session=", "HttpOnly", "Secure", "SameSite=Strict"));
    }

    @Test
    void duplicateEmailIsReportedOnTheField() throws Exception {
        String email = uniqueEmail();
        signUp(email);
        mvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(registration(email))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value(containsString("already exists")));
    }

    @Test
    void writesWithoutACsrfTokenAreRefused() throws Exception {
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(registration(uniqueEmail()))))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousCallersGetAProblemResponse() throws Exception {
        mvc.perform(get("/api/account"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Sign in to continue."));
    }

    @Test
    void borrowersCannotReachAdminEndpoints() throws Exception {
        mvc.perform(get("/api/admin/users").cookie(signUp(uniqueEmail()))).andExpect(status().isForbidden());
    }

    @Test
    void accountLocksAfterRepeatedFailures() throws Exception {
        String email = uniqueEmail();
        signUp(email);
        for (int i = 0; i < User.MAX_FAILED_LOGINS; i++) {
            login(email, "wrong-password").andExpect(status().isUnauthorized());
        }
        login(email, PASSWORD).andExpect(status().isTooManyRequests());
    }

    @Test
    void changingThePasswordEndsOlderSessions() throws Exception {
        String email = uniqueEmail();
        Cookie oldSession = signUp(email);
        mvc.perform(put("/api/account/password").with(csrf()).cookie(oldSession)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"" + PASSWORD + "\",\"newPassword\":\"a-new-password\"}"))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/account").cookie(oldSession)).andExpect(status().isUnauthorized());
        login(email, "a-new-password").andExpect(status().isOk());
    }

    @Test
    void disablingAUserEndsTheirSessionAndBlocksSignIn() throws Exception {
        String email = uniqueEmail();
        Cookie session = signUp(email);
        Long id = userId(session);

        mvc.perform(put("/api/admin/users/" + id + "/status").with(csrf()).cookie(adminSession())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"DISABLED\"}"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/account").cookie(session)).andExpect(status().isUnauthorized());
        login(email, PASSWORD).andExpect(status().isForbidden());
    }

    @Test
    void adminsCannotDisableThemselves() throws Exception {
        Cookie admin = adminSession();
        mvc.perform(put("/api/admin/users/" + userId(admin) + "/status").with(csrf()).cookie(admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"DISABLED\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void userSearchMatchesPartOfTheEmail() throws Exception {
        String email = uniqueEmail();
        signUp(email);
        mvc.perform(get("/api/admin/users").param("query", email.substring(0, 12)).cookie(adminSession()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].email").value(email))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("$2a$"))));
    }

    private ResultActions login(String email, String password) throws Exception {
        return mvc.perform(post("/api/auth/login").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"));
    }
}
