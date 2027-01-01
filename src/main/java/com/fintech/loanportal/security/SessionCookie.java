package com.fintech.loanportal.security;

import com.fintech.loanportal.entity.User;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/** The session lives in an HttpOnly cookie so page scripts can never read it. */
@Component
public class SessionCookie {

    public static final String NAME = "loanme_session";

    private final JwtTokenProvider tokens;
    private final boolean secure;

    public SessionCookie(JwtTokenProvider tokens, @Value("${app.cookie.secure}") boolean secure) {
        this.tokens = tokens;
        this.secure = secure;
    }

    public String issue(User user) {
        return build(tokens.createToken(user.getId(), user.getTokenVersion()), tokens.getLifetime());
    }

    public String clear() {
        return build("", Duration.ZERO);
    }

    private String build(String value, Duration maxAge) {
        return ResponseCookie.from(NAME, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Strict")
                .path("/api")
                .maxAge(maxAge)
                .build()
                .toString();
    }
}
