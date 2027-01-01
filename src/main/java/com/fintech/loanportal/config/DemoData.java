package com.fintech.loanportal.config;

import com.fintech.loanportal.dto.ApplyRequest;
import com.fintech.loanportal.dto.PaymentRequest;
import com.fintech.loanportal.entity.DocumentType;
import com.fintech.loanportal.entity.EmploymentStatus;
import com.fintech.loanportal.entity.LoanType;
import com.fintech.loanportal.entity.PaymentMethod;
import com.fintech.loanportal.entity.RoleName;
import com.fintech.loanportal.service.DocumentService;
import com.fintech.loanportal.service.LoanService;
import com.fintech.loanportal.service.RepaymentService;
import com.fintech.loanportal.service.UserService;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Sample people and applications for local use. Start with SPRING_PROFILES_ACTIVE=demo. */
@Component
@Profile("demo")
public class DemoData implements ApplicationRunner {

    private static final String PASSWORD = "demo-password";

    private final UserService users;
    private final LoanService loans;
    private final DocumentService documents;
    private final RepaymentService repayments;
    private final JdbcTemplate jdbc;
    private final Clock clock;

    public DemoData(
            UserService users,
            LoanService loans,
            DocumentService documents,
            RepaymentService repayments,
            JdbcTemplate jdbc,
            Clock clock) {
        this.users = users;
        this.loans = loans;
        this.documents = documents;
        this.repayments = repayments;
        this.jdbc = jdbc;
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (users.existsByEmail("admin@loanme.test")) {
            return;
        }
        Long admin = user("Thandiwe", "Phiri", "admin", RoleName.ROLE_ADMIN);
        Long chikondi = user("Chikondi", "Banda", "borrower", RoleName.ROLE_USER);
        Long mphatso = user("Mphatso", "Mwale", "mphatso", RoleName.ROLE_USER);
        Long tamanda = user("Tamanda", "Chirwa", "tamanda", RoleName.ROLE_USER);
        Long limbani = user("Limbani", "Gondwe", "limbani", RoleName.ROLE_USER);

        long fees = apply(chikondi, 64, LoanType.EDUCATION, "1200000", 18,
                "Second-year tuition at MUBAS", "780000", "260000", "0", "Nico Holdings");
        loans.startReview(fees, admin);
        loans.approve(fees, "Payslips and fee invoice checked.", admin);
        LocalDate today = LocalDate.now(clock);
        repayments.payOut(fees, today.minusMonths(2).plusDays(5), admin);
        repayments.recordPayment(fees, new PaymentRequest(new BigDecimal("83604.10"), today.minusMonths(1).plusDays(3),
                PaymentMethod.AIRTEL_MONEY, "MP261204.1031.A58213"), admin);

        long minibus = apply(chikondi, 31, LoanType.AUTO, "18000000", 48,
                "Minibus for the Limbe to Blantyre route", "780000", "260000", "88000", "Nico Holdings");
        loans.startReview(minibus, admin);
        loans.reject(minibus, "Repayments would be higher than your monthly income. "
                + "You can apply again with a smaller amount or a second applicant's income.", admin);

        long roof = apply(chikondi, 2, LoanType.PERSONAL, "900000", 12,
                "Roof repairs before the rains", "780000", "260000", "88000", "Nico Holdings");
        loans.startReview(roof, admin);
        documents.accept(roof, upload(roof, chikondi, DocumentType.NATIONAL_ID, "national-id.pdf"), admin);
        documents.reject(roof, upload(roof, chikondi, DocumentType.PROOF_OF_INCOME, "payslip-may.pdf"),
                "This payslip is from May. Send one from the last three months.", admin);
        upload(roof, chikondi, DocumentType.PROOF_OF_INCOME, "payslip-november.pdf");

        apply(mphatso, 1, LoanType.BUSINESS, "4500000", 24,
                "Stock for a hardware shop in Area 23", "2400000", "700000", "0", null);
        apply(tamanda, 4, LoanType.PERSONAL, "3000000", 36,
                "Medical bills", "420000", "190000", "45000", "Queen Elizabeth Central Hospital");
        long house = apply(tamanda, 47, LoanType.HOME, "12000000", 120,
                "Finish building a house in Chigumula", "1900000", "400000", "0", "Queen Elizabeth Central Hospital");
        loans.approve(house, null, admin);
        repayments.payOut(house, today.minusDays(44), admin);
        repayments.recordPayment(house, new PaymentRequest(new BigDecimal("150000"), today.minusDays(10),
                PaymentMethod.BANK_TRANSFER, "FT26356HK2"), admin);
        apply(limbani, 0, LoanType.BUSINESS, "800000", 12,
                "Irrigation pump for a tomato plot", "650000", "210000", "0", null);
    }

    private Long upload(Long applicationId, Long userId, DocumentType type, String fileName) {
        return documents.upload(applicationId, userId, type, fileName, samplePdf(fileName)).getId();
    }

    /** A one-page PDF. Viewers rebuild the missing index, so it opens normally. */
    private static byte[] samplePdf(String title) {
        String text = "BT /F1 18 Tf 72 720 Td (Sample: %s) Tj ET".formatted(title);
        return """
                %%PDF-1.4
                1 0 obj<</Type/Catalog/Pages 2 0 R>>endobj
                2 0 obj<</Type/Pages/Kids[3 0 R]/Count 1>>endobj
                3 0 obj<</Type/Page/Parent 2 0 R/MediaBox[0 0 595 842]/Contents 4 0 R
                /Resources<</Font<</F1<</Type/Font/Subtype/Type1/BaseFont/Helvetica>>>>>>>>endobj
                4 0 obj<</Length %d>>stream
                %s
                endstream endobj
                trailer<</Root 1 0 R>>
                """.formatted(text.length(), text).getBytes(StandardCharsets.US_ASCII);
    }

    private Long user(String firstName, String lastName, String mailbox, RoleName role) {
        return users.create(firstName, lastName, mailbox + "@loanme.test", PASSWORD, role).getId();
    }

    private long apply(
            Long userId, int daysAgo, LoanType type, String amount, int months, String purpose,
            String income, String expenses, String otherLoans, String employer) {
        long id = loans.apply(userId, new ApplyRequest(
                type, new BigDecimal(amount), months, purpose,
                employer == null ? EmploymentStatus.SELF_EMPLOYED : EmploymentStatus.EMPLOYED_FULL_TIME, employer,
                new BigDecimal(income), new BigDecimal(expenses), new BigDecimal(otherLoans))).getId();
        jdbc.update("UPDATE loan_applications SET submitted_at = submitted_at - make_interval(days => ?) WHERE id = ?",
                daysAgo, id);
        jdbc.update("UPDATE application_status_history SET changed_at = changed_at - make_interval(days => ?)"
                + " WHERE application_id = ?", daysAgo, id);
        return id;
    }
}
