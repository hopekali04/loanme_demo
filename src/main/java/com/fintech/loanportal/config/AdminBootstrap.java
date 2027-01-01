package com.fintech.loanportal.config;

import com.fintech.loanportal.entity.RoleName;
import com.fintech.loanportal.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Creates the first administrator from ADMIN_EMAIL and ADMIN_PASSWORD, because nobody can sign up as one. */
@Component
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserService users;
    private final String email;
    private final String password;

    public AdminBootstrap(
            UserService users,
            @Value("${app.admin.email}") String email,
            @Value("${app.admin.password}") String password) {
        this.users = users;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank() || users.existsByEmail(email)) {
            return;
        }
        users.create("Portal", "Admin", email, password, RoleName.ROLE_ADMIN);
        log.info("Created the first administrator account");
    }
}
