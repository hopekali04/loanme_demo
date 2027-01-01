package com.fintech.loanportal.service;

import com.fintech.loanportal.entity.PasswordResetToken;
import com.fintech.loanportal.entity.User;
import com.fintech.loanportal.entity.UserStatus;
import com.fintech.loanportal.exception.ConflictException;
import com.fintech.loanportal.notification.Notifications;
import com.fintech.loanportal.repository.PasswordResetTokenRepository;
import com.fintech.loanportal.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PasswordResetService {

    private static final Duration WAIT_BETWEEN_EMAILS = Duration.ofMinutes(1);

    private final SecureRandom random = new SecureRandom();
    private final PasswordResetTokenRepository tokens;
    private final UserRepository users;
    private final UserService userService;
    private final Notifications notifications;
    private final AuditService audit;

    public PasswordResetService(
            PasswordResetTokenRepository tokens,
            UserRepository users,
            UserService userService,
            Notifications notifications,
            AuditService audit) {
        this.tokens = tokens;
        this.users = users;
        this.userService = userService;
        this.notifications = notifications;
        this.audit = audit;
    }

    /** Says nothing about whether the account exists, so the form cannot be used to look people up. */
    public void request(String email) {
        users.findByEmailIgnoreCase(email.strip())
                .filter(user -> user.getStatus() == UserStatus.ACTIVE)
                .ifPresent(this::sendLink);
    }

    private void sendLink(User user) {
        Instant now = Instant.now();
        if (tokens.existsByUserIdAndCreatedAtAfter(user.getId(), now.minus(WAIT_BETWEEN_EMAILS))) {
            return;
        }
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        tokens.deleteForUser(user.getId());
        tokens.save(new PasswordResetToken(user.getId(), hash(token), now));
        notifications.passwordReset(user, token);
        audit.record("PASSWORD_RESET_REQUESTED", "Asked for a password reset link", user.getId());
    }

    public void reset(String token, String newPassword) {
        Long userId = tokens.findByTokenHash(hash(token))
                .filter(found -> !found.isExpired(Instant.now()))
                .map(PasswordResetToken::getUserId)
                .orElseThrow(PasswordResetService::unusable);
        if (tokens.deleteForUser(userId) == 0) {
            throw unusable();
        }
        userService.resetPassword(userId, newPassword);
    }

    private static ConflictException unusable() {
        return new ConflictException("This link has expired or was already used. Ask for a new one.");
    }

    private static String hash(String token) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
