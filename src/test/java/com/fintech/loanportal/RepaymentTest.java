package com.fintech.loanportal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fintech.loanportal.support.IntegrationTest;
import jakarta.servlet.http.Cookie;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.ResultActions;

class RepaymentTest extends IntegrationTest {

    private static final String TOTAL = "1084990.51";

    @Autowired
    private Clock clock;

    @Autowired
    private JdbcTemplate jdbc;

    private Cookie borrower;
    private Cookie admin;
    private long id;
    private LocalDate today;

    @BeforeEach
    void approveLoan() throws Exception {
        borrower = signUp(uniqueEmail());
        admin = adminSession();
        id = applicationOf(borrower);
        today = LocalDate.now(clock);
    }

    @Test
    void onlyAnApprovedApplicationCanBePaidOutAndOnlyOnce() throws Exception {
        payOut(today).andExpect(status().isConflict()).andExpect(jsonPath("$.detail", containsString("Approve")));
        approve();
        payOut(today.plusDays(1)).andExpect(jsonPath("$.errors.paidOutOn").value("This date is in the future"));
        payOut(today.minusDays(1)).andExpect(jsonPath("$.errors.paidOutOn").exists());
        payOut(today).andExpect(status().isCreated())
                .andExpect(jsonPath("$.instalments", hasSize(12)))
                .andExpect(jsonPath("$.instalments[0].dueOn").value(today.plusMonths(1).toString()))
                .andExpect(jsonPath("$.outstanding").value(Double.parseDouble(TOTAL)));
        payOut(today).andExpect(status().isConflict());
    }

    @Test
    void theBorrowerSeesPaymentsButNotWhoRecordedThem() throws Exception {
        startLoan();
        pay("90415.88", "TX-" + UUID.randomUUID()).andExpect(status().isCreated())
                .andExpect(jsonPath("$.payments[0].recordedBy").exists());

        mvc.perform(get("/api/applications/" + id + "/loan").cookie(borrower))
                .andExpect(jsonPath("$.paid").value(90415.88))
                .andExpect(jsonPath("$.instalments[0].status").value("PAID"))
                .andExpect(jsonPath("$.next.dueOn").value(today.plusMonths(2).toString()))
                .andExpect(jsonPath("$.payments[0].recordedBy").doesNotExist());
        mvc.perform(get("/api/applications/" + id + "/loan").cookie(signUp(uniqueEmail())))
                .andExpect(status().isNotFound());
        send("/payments", "{}", borrower).andExpect(status().isForbidden());
    }

    @Test
    void aPaymentCannotExceedTheBalanceOrRepeatAReceipt() throws Exception {
        startLoan();
        String receipt = "tx-" + UUID.randomUUID();
        pay("1084990.52", receipt)
                .andExpect(jsonPath("$.errors.amount", containsString("MK1,084,990.51 or less")));
        pay("1000", receipt).andExpect(status().isCreated());
        pay("1000", receipt.toUpperCase()).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.reference").value("A payment with this number is already recorded"));
        pay("0", "TX-" + UUID.randomUUID()).andExpect(jsonPath("$.errors.amount").exists());
    }

    @Test
    void payingEverythingClosesTheLoanAndCancellingReopensIt() throws Exception {
        startLoan();
        String receipt = "TX-" + UUID.randomUUID();
        String body = pay(TOTAL, receipt).andExpect(jsonPath("$.outstanding").value(0.0))
                .andExpect(jsonPath("$.next").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        expectStatus("REPAID");
        pay("1", "TX-" + UUID.randomUUID()).andExpect(jsonPath("$.errors.amount").value("This loan is already repaid"));
        payOut(today).andExpect(status().isConflict());

        long payment = json.readTree(body).at("/payments/0/id").asLong();
        send("/payments/" + payment + "/cancel", "{\"reason\":\"\"}", admin).andExpect(status().isBadRequest());
        send("/payments/" + payment + "/cancel", "{\"reason\":\"Wrong loan\"}", admin)
                .andExpect(jsonPath("$.payments[0].cancelled").value(true))
                .andExpect(jsonPath("$.paid").value(0));
        expectStatus("PAID_OUT");
        send("/payments/" + payment + "/cancel", "{\"reason\":\"Again\"}", admin).andExpect(status().isConflict());
        // The receipt is free again, so it can go to the right loan.
        pay("1000", receipt).andExpect(status().isCreated());
    }

    @Test
    void paymentsRecordedTogetherCannotOverpay() throws Exception {
        startLoan();
        var results = Stream.generate(() -> CompletableFuture.supplyAsync(() -> {
            try {
                return pay("700000", "TX-" + UUID.randomUUID()).andReturn().getResponse().getStatus();
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        })).limit(4).toList();
        assertThat(results.stream().map(CompletableFuture::join)).containsOnlyOnce(201).hasSize(4);
    }

    @Test
    void theLoanListPutsOverdueLoansFirst() throws Exception {
        startLoan();
        String reference = "LN-%06d".formatted(id);
        list(reference, true).andExpect(jsonPath("$.items", hasSize(0)));

        jdbc.update("UPDATE loan_instalments SET due_on = ? WHERE loan_id = ? AND number = 1", today.minusDays(3), id);
        pay("415.88", "TX-" + UUID.randomUUID()).andExpect(jsonPath("$.overdue").value(90000.0));
        list(reference, true)
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].id").value(id))
                .andExpect(jsonPath("$.items[0].overdue").value(90000.0))
                .andExpect(jsonPath("$.items[0].nextDueOn").value(today.minusDays(3).toString()))
                .andExpect(jsonPath("$.items[0].borrowerName").value("Chikondi Banda"));
    }

    private void startLoan() throws Exception {
        approve();
        payOut(today).andExpect(status().isCreated());
    }

    private void approve() throws Exception {
        mvc.perform(request("/api/admin/applications/" + id + "/approve", "{}", admin)).andExpect(status().isOk());
    }

    private ResultActions payOut(LocalDate date) throws Exception {
        return send("", "{\"paidOutOn\":\"" + date + "\"}", admin);
    }

    private ResultActions pay(String amount, String reference) throws Exception {
        return send("/payments", """
                {"amount":%s,"paidOn":"%s","method":"BANK_TRANSFER","reference":"%s"}"""
                .formatted(amount, today, reference), admin);
    }

    private ResultActions send(String path, String body, Cookie as) throws Exception {
        return mvc.perform(request("/api/admin/applications/" + id + "/loan" + path, body, as));
    }

    private static RequestBuilder request(String path, String body, Cookie as) {
        return post(path)
                .with(csrf()).cookie(as).contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private ResultActions list(String query, boolean overdue) throws Exception {
        return mvc.perform(get("/api/admin/loans").cookie(admin)
                .param("query", query).param("overdue", String.valueOf(overdue)));
    }

    private void expectStatus(String expected) throws Exception {
        mvc.perform(get("/api/applications/" + id).cookie(borrower)).andExpect(jsonPath("$.status").value(expected));
    }
}
