package com.fintech.loanportal.support;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintech.loanportal.dto.LoginRequest;
import com.fintech.loanportal.dto.RegisterRequest;
import com.fintech.loanportal.security.SessionCookie;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import jakarta.servlet.http.Cookie;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Runs the whole application against a real Postgres that lives as long as the test JVM. Set
 * TEST_DATABASE_URL to an empty database owned by "postgres" to skip starting one.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class IntegrationTest {

    protected static final String PASSWORD = "correct-horse";
    private static final String ADMIN_EMAIL = "admin@loanme.test";
    private static final String JDBC_URL = databaseUrl();

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected ObjectMapper json;

    private static String databaseUrl() {
        String existing = System.getenv("TEST_DATABASE_URL");
        if (existing != null) {
            return existing;
        }
        try {
            return EmbeddedPostgres.start().getJdbcUrl("postgres", "postgres");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> JDBC_URL);
        registry.add("spring.datasource.username", () -> "postgres");
        registry.add("spring.datasource.password", () -> "postgres");
        registry.add("app.jwt.secret", () -> "test-secret-that-is-long-enough-for-hs256");
        registry.add("app.security.bcrypt-strength", () -> "4");
        registry.add("app.admin.email", () -> ADMIN_EMAIL);
        registry.add("app.admin.password", () -> PASSWORD);
    }

    protected static String uniqueEmail() {
        return UUID.randomUUID() + "@example.com";
    }

    protected static RegisterRequest registration(String email) {
        return new RegisterRequest("Chikondi", "Banda", email, PASSWORD);
    }

    protected Cookie signUp(String email) throws Exception {
        return session("/api/auth/register", registration(email));
    }

    protected Cookie adminSession() throws Exception {
        return session("/api/auth/login", new LoginRequest(ADMIN_EMAIL, PASSWORD));
    }

    protected Long userId(Cookie session) throws Exception {
        String body = mvc.perform(get("/api/account").cookie(session))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("id").asLong();
    }

    /** A personal loan of MK900,000 over 12 months at 36%, which is MK90,415.88 a month. */
    protected long applicationOf(Cookie session) throws Exception {
        String body = mvc.perform(post("/api/applications").with(csrf()).cookie(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"loanType":"PERSONAL","amount":900000,"termMonths":12,"purpose":"School fees",
                                 "employmentStatus":"SELF_EMPLOYED","netMonthlyIncome":780000,
                                 "monthlyExpenses":260000,"existingRepayments":0}"""))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("id").asLong();
    }

    private Cookie session(String path, Object body) throws Exception {
        return mvc.perform(post(path).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().is2xxSuccessful())
                .andReturn().getResponse().getCookie(SessionCookie.NAME);
    }
}
