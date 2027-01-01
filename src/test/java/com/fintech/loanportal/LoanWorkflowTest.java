package com.fintech.loanportal;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fintech.loanportal.dto.ApplyRequest;
import com.fintech.loanportal.entity.EmploymentStatus;
import com.fintech.loanportal.entity.LoanType;
import com.fintech.loanportal.support.IntegrationTest;
import jakarta.servlet.http.Cookie;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

class LoanWorkflowTest extends IntegrationTest {

    private Cookie borrower;
    private Cookie admin;

    @BeforeEach
    void signIn() throws Exception {
        borrower = signUp(uniqueEmail());
        admin = adminSession();
    }

    @Test
    void calculatorIsPublicAndUsesTheProductRate() throws Exception {
        mvc.perform(get("/api/loans/products")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(5)));
        send("/api/loans/calculate", "{\"loanType\":\"PERSONAL\",\"amount\":1000000,\"termMonths\":12}", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.monthlyPayment").value(100462.09))
                .andExpect(jsonPath("$.schedule", hasSize(12)));
    }

    @Test
    void amountsOutsideTheProductLimitsAreRefused() throws Exception {
        send("/api/loans/calculate", "{\"loanType\":\"PERSONAL\",\"amount\":99999,\"termMonths\":12}", null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.amount").value("Enter an amount from MK100,000 to MK10,000,000"));
    }

    @Test
    void employedApplicantsMustNameTheirEmployer() throws Exception {
        apply(request("900000", EmploymentStatus.EMPLOYED_FULL_TIME, null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.employerName").exists());
    }

    @Test
    void approvalIsVisibleToTheBorrowerAndAudited() throws Exception {
        long id = submit("900000");

        act(id, "review", "", admin).andExpect(jsonPath("$.status").value("UNDER_REVIEW"));
        act(id, "approve", "{\"note\":\"Payslips checked\"}", admin)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.review.applicant.firstName").value("Chikondi"));

        mvc.perform(get("/api/applications/" + id).cookie(borrower))
                .andExpect(jsonPath("$.decisionNote").value("Payslips checked"))
                .andExpect(jsonPath("$.history", hasSize(3)))
                .andExpect(jsonPath("$.history[2].changedBy").value("LoanMe"))
                .andExpect(jsonPath("$.review").doesNotExist());
        mvc.perform(get("/api/admin/audit-logs").param("query", "Approved LN-%06d".formatted(id)).cookie(admin))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].applicationId").value(id));
    }

    @Test
    void rejectionNeedsAReason() throws Exception {
        long id = submit("900000");
        act(id, "reject", "{\"reason\":\" \"}", admin)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.reason").exists());
        act(id, "reject", "{\"reason\":\"Income could not be confirmed\"}", admin).andExpect(status().isOk());
    }

    @Test
    void aDecidedApplicationCannotChangeAgain() throws Exception {
        long id = submit("900000");
        act(id, "approve", "{}", admin).andExpect(status().isOk());
        act(id, "reject", "{\"reason\":\"Changed my mind\"}", admin).andExpect(status().isConflict());
        withdraw(id).andExpect(status().isConflict());
    }

    @Test
    void onlyOneOpenApplicationPerLoanType() throws Exception {
        long id = submit("900000");
        apply(request("900000", EmploymentStatus.SELF_EMPLOYED, null)).andExpect(status().isConflict());
        withdraw(id).andExpect(jsonPath("$.status").value("WITHDRAWN"));
        apply(request("900000", EmploymentStatus.SELF_EMPLOYED, null)).andExpect(status().isCreated());
    }

    @Test
    void borrowersCannotSeeOrDecideOtherPeoplesApplications() throws Exception {
        long id = submit("900000");
        Cookie stranger = signUp(uniqueEmail());
        mvc.perform(get("/api/applications/" + id).cookie(stranger)).andExpect(status().isNotFound());
        act(id, "approve", "{}", borrower).andExpect(status().isForbidden());
    }

    @Test
    void reviewersSeeWhenRepaymentsAreTooHigh() throws Exception {
        long id = submit("200000");
        mvc.perform(get("/api/admin/applications/" + id).cookie(admin))
                .andExpect(jsonPath("$.review.repaymentRatio").value(0.5023))
                .andExpect(jsonPath("$.review.concerns[0]").value(containsString("51% of net income")));
    }

    @Test
    void adminsCanFindAnApplicationByReferenceAndStatus() throws Exception {
        long id = submit("900000");
        mvc.perform(get("/api/admin/applications").cookie(admin)
                        .param("query", "ln-%06d".formatted(id)).param("status", "SUBMITTED"))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].id").value(id));
        mvc.perform(get("/api/admin/applications/counts").cookie(admin))
                .andExpect(jsonPath("$.SUBMITTED").isNumber());
    }

    private static ApplyRequest request(String income, EmploymentStatus employment, String employer) {
        return new ApplyRequest(
                LoanType.PERSONAL, new BigDecimal("1000000"), 12, "School fees", employment, employer,
                new BigDecimal(income), BigDecimal.ZERO, BigDecimal.ZERO);
    }

    private long submit(String income) throws Exception {
        String body = apply(request(income, EmploymentStatus.SELF_EMPLOYED, null))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("id").asLong();
    }

    private ResultActions apply(ApplyRequest request) throws Exception {
        return send("/api/applications", json.writeValueAsString(request), borrower);
    }

    private ResultActions withdraw(long id) throws Exception {
        return send("/api/applications/" + id + "/withdraw", "", borrower);
    }

    private ResultActions act(long id, String action, String body, Cookie as) throws Exception {
        return send("/api/admin/applications/" + id + "/" + action, body, as);
    }

    private ResultActions send(String path, String body, Cookie as) throws Exception {
        var request = post(path).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body);
        return mvc.perform(as == null ? request : request.cookie(as));
    }
}
