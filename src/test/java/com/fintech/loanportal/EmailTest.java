package com.fintech.loanportal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fintech.loanportal.notification.Email;
import com.fintech.loanportal.support.IntegrationTest;
import jakarta.servlet.http.Cookie;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.ResultActions;

@RecordApplicationEvents
class EmailTest extends IntegrationTest {

    @Autowired
    private ApplicationEvents events;

    @Autowired
    private JdbcTemplate jdbc;

    private String email;
    private Cookie borrower;

    @BeforeEach
    void register() throws Exception {
        email = uniqueEmail();
        borrower = signUp(email);
    }

    @Test
    void aResetLinkWorksOnceAndEndsOtherSessions() throws Exception {
        String token = askForToken();
        reset(token, "short").andExpect(jsonPath("$.errors.newPassword").exists());
        reset(token, "a-new-password").andExpect(status().isNoContent());

        mvc.perform(get("/api/account").cookie(borrower)).andExpect(status().isUnauthorized());
        login(PASSWORD).andExpect(status().isUnauthorized());
        login("a-new-password").andExpect(status().isOk());
        reset(token, "another-password").andExpect(status().isConflict());
        assertThat(sent()).extracting(Email::subject).contains("Your LoanMe password was changed");
    }

    @Test
    void aResetUnlocksTheAccount() throws Exception {
        for (int i = 0; i < 5; i++) {
            login("wrong-password");
        }
        login(PASSWORD).andExpect(status().isTooManyRequests());
        reset(askForToken(), "a-new-password").andExpect(status().isNoContent());
        login("a-new-password").andExpect(status().isOk());
    }

    @Test
    void anOldLinkIsRefused() throws Exception {
        String token = askForToken();
        jdbc.update("UPDATE password_reset_tokens SET expires_at = now() WHERE user_id = ?", userId(borrower));
        reset(token, "a-new-password").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail", containsString("expired")));
    }

    @Test
    void changingThePasswordCancelsAnOpenLink() throws Exception {
        String token = askForToken();
        mvc.perform(put("/api/account/password")
                        .with(csrf()).cookie(borrower).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"" + PASSWORD + "\",\"newPassword\":\"changed-by-me\"}"))
                .andExpect(status().is2xxSuccessful());
        reset(token, "a-new-password").andExpect(status().isConflict());
    }

    @Test
    void theAnswerIsTheSameForUnknownAddresses() throws Exception {
        forgot(uniqueEmail()).andExpect(status().isAccepted());
        assertThat(sent()).isEmpty();

        forgot(email).andExpect(status().isAccepted());
        forgot(email).andExpect(status().isAccepted());
        assertThat(sent()).as("one email a minute").hasSize(1);
    }

    @Test
    void theBorrowerHearsAboutEachDecision() throws Exception {
        long id = applicationOf(borrower);
        String path = "/api/admin/applications/" + id;
        send(path + "/approve", "{\"note\":\"Payslips checked.\"}").andExpect(status().isOk());

        assertThat(sent()).hasSize(2).allSatisfy(message -> {
            assertThat(message.to()).isEqualTo(email);
            assertThat(message.text()).startsWith("Hello Chikondi,").contains("/applications/" + id);
        });
        assertThat(sent().get(1).text()).contains("MK900,000 is approved").contains("Payslips checked.");
    }

    private String askForToken() throws Exception {
        forgot(email).andExpect(status().isAccepted());
        String text = sent().get(sent().size() - 1).text();
        return text.substring(text.indexOf('#') + 1).lines().findFirst().orElseThrow();
    }

    private List<Email> sent() {
        return events.stream(Email.class).toList();
    }

    private ResultActions forgot(String address) throws Exception {
        return send("/api/auth/forgot-password", "{\"email\":\"" + address + "\"}");
    }

    private ResultActions reset(String token, String password) throws Exception {
        return send("/api/auth/reset-password",
                "{\"token\":\"" + token + "\",\"newPassword\":\"" + password + "\"}");
    }

    private ResultActions login(String password) throws Exception {
        return send("/api/auth/login", "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}");
    }

    private ResultActions send(String path, String body) throws Exception {
        var request = post(path).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body);
        return mvc.perform(path.contains("/admin/") ? request.cookie(adminSession()) : request);
    }
}
