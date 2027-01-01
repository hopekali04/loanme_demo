package com.fintech.loanportal.service;

import com.fintech.loanportal.dto.ChangePasswordRequest;
import com.fintech.loanportal.dto.RegisterRequest;
import com.fintech.loanportal.dto.UpdateProfileRequest;
import com.fintech.loanportal.entity.Role;
import com.fintech.loanportal.entity.RoleName;
import com.fintech.loanportal.entity.User;
import com.fintech.loanportal.entity.UserStatus;
import com.fintech.loanportal.exception.ConflictException;
import com.fintech.loanportal.exception.InvalidFieldException;
import com.fintech.loanportal.exception.NotFoundException;
import com.fintech.loanportal.notification.Notifications;
import com.fintech.loanportal.repository.PasswordResetTokenRepository;
import com.fintech.loanportal.repository.RoleRepository;
import com.fintech.loanportal.repository.UserRepository;
import java.time.Instant;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {

    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwords;
    private final AuditService audit;
    private final PasswordResetTokenRepository resetTokens;
    private final Notifications notifications;

    public UserService(
            UserRepository users,
            RoleRepository roles,
            PasswordEncoder passwords,
            AuditService audit,
            PasswordResetTokenRepository resetTokens,
            Notifications notifications) {
        this.users = users;
        this.roles = roles;
        this.passwords = passwords;
        this.audit = audit;
        this.resetTokens = resetTokens;
        this.notifications = notifications;
    }

    public User register(RegisterRequest request) {
        if (existsByEmail(request.email())) {
            throw new InvalidFieldException("email", "An account with this email already exists");
        }
        User user = create(
                request.firstName(), request.lastName(), request.email(), request.password(), RoleName.ROLE_USER);
        user.recordLogin(Instant.now());
        audit.record("USER_REGISTERED", "Created an account", user.getId());
        return user;
    }

    public User create(String firstName, String lastName, String email, String password, RoleName roleName) {
        Role role = roles.findByName(roleName).orElseThrow();
        return users.save(new User(
                firstName.strip(),
                lastName.strip(),
                email.strip().toLowerCase(Locale.ROOT),
                passwords.encode(password),
                role));
    }

    public User recordLogin(Long userId) {
        User user = get(userId);
        user.recordLogin(Instant.now());
        audit.record("LOGIN_SUCCEEDED", "Signed in", userId);
        return user;
    }

    public void recordFailedLogin(String email) {
        users.findByEmailIgnoreCase(email).ifPresent(user -> {
            user.recordFailedLogin(Instant.now());
            audit.record("LOGIN_FAILED", "Entered the wrong password", user.getId());
        });
    }

    public User updateProfile(Long userId, UpdateProfileRequest request) {
        User user = get(userId);
        String phone = request.phoneNumber() == null || request.phoneNumber().isBlank() ? null : request.phoneNumber();
        user.updateProfile(request.firstName().strip(), request.lastName().strip(), phone);
        audit.record("PROFILE_UPDATED", "Updated their profile", userId);
        return user;
    }

    public User changePassword(Long userId, ChangePasswordRequest request) {
        User user = get(userId);
        if (!passwords.matches(request.currentPassword(), user.getPassword())) {
            throw new InvalidFieldException("currentPassword", "This is not your current password");
        }
        user.changePassword(passwords.encode(request.newPassword()));
        resetTokens.deleteForUser(userId);
        audit.record("PASSWORD_CHANGED", "Changed their password", userId);
        notifications.passwordChanged(user);
        return user;
    }

    /** For people who proved they own the mailbox. Also unlocks the account and ends every session. */
    public void resetPassword(Long userId, String newPassword) {
        User user = get(userId);
        user.changePassword(passwords.encode(newPassword));
        audit.record("PASSWORD_RESET", "Reset their password by email", userId);
        notifications.passwordChanged(user);
    }

    public User changeStatus(Long userId, UserStatus status, Long actorId) {
        if (userId.equals(actorId)) {
            throw new ConflictException("You cannot change the status of your own account.");
        }
        User user = get(userId);
        user.changeStatus(status);
        audit.record(
                status == UserStatus.DISABLED ? "USER_DISABLED" : "USER_ENABLED",
                (status == UserStatus.DISABLED ? "Disabled " : "Enabled ") + user.getEmail(),
                actorId);
        return user;
    }

    @Transactional(readOnly = true)
    public User get(Long userId) {
        return users.findById(userId).orElseThrow(() -> new NotFoundException("That user does not exist."));
    }

    @Transactional(readOnly = true)
    public Page<User> search(String query, Pageable page) {
        return users.search(query == null ? "" : query.strip(), page);
    }

    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return users.existsByEmailIgnoreCase(email.strip());
    }
}
