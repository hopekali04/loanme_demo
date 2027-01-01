package com.fintech.loanportal.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Sends after the change is saved and outside the request, so a slow or broken mail server never
 * blocks a loan decision, and no email goes out for a change that was rolled back.
 */
@Component
class Mailer {

    private static final Logger log = LoggerFactory.getLogger(Mailer.class);

    private final JavaMailSender sender;
    private final String from;
    private final boolean enabled;

    Mailer(JavaMailSender sender, @Value("${app.mail.from}") String from, @Value("${spring.mail.host}") String host) {
        this.sender = sender;
        this.from = from;
        this.enabled = !host.isBlank();
        if (!enabled) {
            log.warn("MAIL_HOST is not set, so no email will be sent");
        }
    }

    @Async
    @TransactionalEventListener
    public void send(Email email) {
        if (!enabled) {
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email.to());
        message.setSubject(email.subject());
        message.setText(email.text());
        try {
            sender.send(message);
        } catch (MailException e) {
            // The subject is safe to log. The text may hold a reset link.
            log.error("Could not send \"{}\"", email.subject(), e);
        }
    }
}
