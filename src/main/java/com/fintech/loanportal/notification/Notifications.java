package com.fintech.loanportal.notification;

import com.fintech.loanportal.entity.Document;
import com.fintech.loanportal.entity.Loan;
import com.fintech.loanportal.entity.LoanApplication;
import com.fintech.loanportal.entity.PasswordResetToken;
import com.fintech.loanportal.entity.Payment;
import com.fintech.loanportal.entity.User;
import com.fintech.loanportal.service.Kwacha;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/** Every email the portal sends. */
@Component
public class Notifications {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.UK);

    private final ApplicationEventPublisher events;
    private final String url;

    public Notifications(ApplicationEventPublisher events, @Value("${app.url}") String url) {
        this.events = events;
        this.url = url.replaceAll("/+$", "");
    }

    public void applicationReceived(LoanApplication application) {
        about(application, "We have your application " + application.getReference(), """
                We have your application for %s over %d months.

                Add your national ID and a proof of income so a reviewer can check it:
                %s""".formatted(Kwacha.whole(application.getAmount()), application.getTermMonths(), link(application)));
    }

    public void approved(LoanApplication application) {
        about(application, "Your loan %s is approved".formatted(application.getReference()), """
                Your loan of %s is approved.%s

                We will email you again when the money is sent. You can read the details here:
                %s""".formatted(Kwacha.whole(application.getAmount()), note(application), link(application)));
    }

    public void rejected(LoanApplication application) {
        about(application, "We could not approve " + application.getReference(), """
                We could not approve your application for %s.%s

                You can apply again at any time. Your application is here:
                %s""".formatted(Kwacha.whole(application.getAmount()), note(application), link(application)));
    }

    public void paidOut(LoanApplication application, Loan loan, LocalDate today) {
        var first = loan.progress(today).get(0).instalment();
        about(application, "We have sent the money for " + application.getReference(), """
                We sent %s on %s.

                Your first payment of %s is due on %s. The full schedule is here:
                %s""".formatted(
                Kwacha.whole(application.getAmount()), DAY.format(loan.getPaidOutOn()),
                Kwacha.exact(first.payment()), DAY.format(first.dueOn()), link(application)));
    }

    public void paymentReceived(LoanApplication application, Loan loan, Payment payment) {
        about(application, "We received " + Kwacha.exact(payment.getAmount()), """
                We received %s for %s on %s. Your receipt or transaction number is %s.

                You have %s left to pay:
                %s""".formatted(
                Kwacha.exact(payment.getAmount()), application.getReference(), DAY.format(payment.getPaidOn()),
                payment.getReference(), Kwacha.exact(loan.getOutstanding()), link(application)));
    }

    public void paymentCancelled(LoanApplication application, Loan loan, Payment payment) {
        about(application, "We corrected a payment on " + application.getReference(), """
                We cancelled a payment of %s that was recorded by mistake. Reason: %s

                You have %s left to pay:
                %s""".formatted(
                Kwacha.exact(payment.getAmount()), payment.getCancelReason(),
                Kwacha.exact(loan.getOutstanding()), link(application)));
    }

    public void documentRejected(Document document) {
        LoanApplication application = document.getApplication();
        about(application, "Please send another document for " + application.getReference(), """
                We could not accept %s. Reason: %s

                Upload another one here:
                %s""".formatted(document.getFileName(), document.getRejectReason(), link(application)));
    }

    /** The token follows a #, so browsers keep it out of server logs and referrer headers. */
    public void passwordReset(User user, String token) {
        send(user, "Reset your LoanMe password", """
                Choose a new password here. The link works once, for %d minutes:
                %s/reset-password#%s

                If you did not ask for this, ignore this email. Your password stays the same."""
                .formatted(PasswordResetToken.LIFETIME.toMinutes(), url, token));
    }

    public void passwordChanged(User user) {
        send(user, "Your LoanMe password was changed", """
                Your password was changed and your other devices were signed out.

                If this was not you, reset it now:
                %s/forgot-password""".formatted(url));
    }

    private void about(LoanApplication application, String subject, String text) {
        send(application.getUser(), subject, text);
    }

    private void send(User user, String subject, String text) {
        events.publishEvent(new Email(
                user.getEmail(), subject, "Hello %s,\n\n%s\n\nLoanMe\n".formatted(user.getFirstName(), text)));
    }

    private String link(LoanApplication application) {
        return "%s/applications/%d".formatted(url, application.getId());
    }

    private static String note(LoanApplication application) {
        return application.getDecisionNote() == null ? "" : "\n\n" + application.getDecisionNote();
    }
}
