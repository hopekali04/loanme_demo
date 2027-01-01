package com.fintech.loanportal.security;

import com.fintech.loanportal.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokens;
    private final UserRepository users;

    public JwtAuthenticationFilter(JwtTokenProvider tokens, UserRepository users) {
        this.tokens = tokens;
        this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Cookie cookie = WebUtils.getCookie(request, SessionCookie.NAME);
        if (cookie != null) {
            tokens.parse(cookie.getValue()).ifPresent(this::authenticate);
        }
        chain.doFilter(request, response);
    }

    private void authenticate(JwtTokenProvider.Session session) {
        users.findById(session.userId())
                .map(UserPrincipal::new)
                .filter(user -> user.isEnabled() && user.getTokenVersion() == session.tokenVersion())
                .ifPresent(user -> {
                    SecurityContext context = SecurityContextHolder.createEmptyContext();
                    context.setAuthentication(
                            UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities()));
                    SecurityContextHolder.setContext(context);
                });
    }
}
