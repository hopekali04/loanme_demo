package com.fintech.loanportal;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fintech.loanportal.support.IntegrationTest;
import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;

class DocumentTest extends IntegrationTest {

    private static final byte[] PDF = "%PDF-1.4 sample".getBytes(StandardCharsets.US_ASCII);

    private Cookie borrower;
    private Cookie admin;
    private String own;
    private String review;

    @BeforeEach
    void applyForLoan() throws Exception {
        borrower = signUp(uniqueEmail());
        admin = adminSession();
        long id = applicationOf(borrower);
        own = "/api/applications/" + id + "/documents";
        review = "/api/admin/applications/" + id + "/documents";
    }

    @Test
    void aBorrowerUploadsAndDownloadsTheSameFile() throws Exception {
        long id = uploaded("C:\\scans\\national id.pdf", PDF);

        mvc.perform(get(own).cookie(borrower))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].fileName").value("national id.pdf"))
                .andExpect(jsonPath("$[0].sizeBytes").value(PDF.length))
                .andExpect(jsonPath("$[0].status").value("WAITING"));
        mvc.perform(get(own + "/" + id + "/file").cookie(borrower))
                .andExpect(status().isOk())
                .andExpect(content().bytes(PDF))
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition", containsString("attachment")))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    @Test
    void theContentDecidesTheFileType() throws Exception {
        byte[] page = "<script>alert(1)</script>".getBytes(StandardCharsets.US_ASCII);
        upload("payslip.pdf", page)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.file").value("Choose a PDF, JPG or PNG file"));
        upload("empty.pdf", new byte[0]).andExpect(status().isBadRequest());
    }

    @Test
    void borrowersCannotReachEachOthersDocuments() throws Exception {
        long id = uploaded("id.pdf", PDF);
        Cookie stranger = signUp(uniqueEmail());

        mvc.perform(get(own).cookie(stranger)).andExpect(status().isNotFound());
        mvc.perform(get(own + "/" + id + "/file").cookie(stranger)).andExpect(status().isNotFound());
        mvc.perform(delete(own + "/" + id).with(csrf()).cookie(stranger)).andExpect(status().isNotFound());
        mvc.perform(get(review + "/" + id + "/file").cookie(borrower)).andExpect(status().isForbidden());

        // A document number from another application does not work on your own either.
        String strangersOwn = "/api/applications/" + applicationOf(stranger) + "/documents/";
        mvc.perform(get(strangersOwn + id + "/file").cookie(stranger)).andExpect(status().isNotFound());
    }

    @Test
    void anAcceptedDocumentStays() throws Exception {
        long id = uploaded("id.pdf", PDF);
        check(id, "accept", null).andExpect(jsonPath("$.status").value("ACCEPTED"));
        check(id, "reject", "{\"reason\":\"Blurred\"}").andExpect(status().isConflict());
        mvc.perform(delete(own + "/" + id).with(csrf()).cookie(borrower)).andExpect(status().isConflict());
    }

    @Test
    void aRejectedDocumentShowsTheReasonAndCanBeReplaced() throws Exception {
        long id = uploaded("id.pdf", PDF);
        check(id, "reject", "{\"reason\":\"\"}").andExpect(status().isBadRequest());
        check(id, "reject", "{\"reason\":\"The photo is blurred\"}").andExpect(status().isOk());

        mvc.perform(get(own).cookie(borrower)).andExpect(jsonPath("$[0].rejectReason").value("The photo is blurred"));
        mvc.perform(delete(own + "/" + id).with(csrf()).cookie(borrower)).andExpect(status().isNoContent());
        uploaded("better.pdf", PDF);
    }

    @Test
    void openingADocumentAsAnAdministratorIsRecorded() throws Exception {
        long id = uploaded("id.pdf", PDF);
        mvc.perform(get(review + "/" + id + "/file").cookie(admin)).andExpect(content().bytes(PDF));

        String reference = "LN-%06d".formatted(Long.parseLong(own.split("/")[3]));
        mvc.perform(get("/api/admin/audit-logs").param("query", "Opened national ID for " + reference).cookie(admin))
                .andExpect(jsonPath("$.items", hasSize(1)));
    }

    @Test
    void documentsAreFixedOnceTheApplicationIsClosed() throws Exception {
        long id = uploaded("id.pdf", PDF);
        mvc.perform(post(own.replace("/documents", "/withdraw")).with(csrf()).cookie(borrower))
                .andExpect(status().isOk());

        upload("late.pdf", PDF).andExpect(status().isConflict());
        check(id, "accept", null).andExpect(status().isConflict());
        mvc.perform(get(own + "/" + id + "/file").cookie(borrower)).andExpect(status().isOk());
    }

    @Test
    void anApplicationHoldsTenDocuments() throws Exception {
        for (int i = 0; i < 10; i++) {
            uploaded("page.pdf", PDF);
        }
        upload("page.pdf", PDF)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail", containsString("10 documents")));
    }

    private ResultActions upload(String name, byte[] bytes) throws Exception {
        return mvc.perform(multipart(own)
                .file(new MockMultipartFile("file", name, "application/pdf", bytes))
                .param("type", "NATIONAL_ID").with(csrf()).cookie(borrower));
    }

    private long uploaded(String name, byte[] bytes) throws Exception {
        String body = upload(name, bytes).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("id").asLong();
    }

    private ResultActions check(long id, String action, String body) throws Exception {
        return mvc.perform(post(review + "/" + id + "/" + action).with(csrf()).cookie(admin)
                .contentType(MediaType.APPLICATION_JSON).content(body == null ? "" : body));
    }

    private long applicationOf(Cookie session) throws Exception {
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
}
