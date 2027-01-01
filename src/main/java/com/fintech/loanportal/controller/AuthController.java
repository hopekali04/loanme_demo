package com.fintech.loanportal.controller;

import com.fintech.loanportal.dto.ForgotPasswordRequest;
import com.fintech.loanportal.dto.LoginRequest;
import com.fintech.loanportal.dto.RegisterRequest;
import com.fintech.loanportal.dto.ResetPasswordRequest;
import com.fintech.loanportal.dto.UserResponse;
import com.fintech.loanportal.entity.User;
import com.fintech.loanportal.security.SessionCookie;
import com.fintech.loanportal.security.UserPrincipal;
import com.fintech.loanportal.service.PasswordResetService;
import com.fintech.loanportal.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication")
public class AuthController {

    private final AuthenticationManager authentication;
    private final UserService users;
    private final SessionCookie cookie;
    private final PasswordResetService passwordReset;

    public AuthController(
            AuthenticationManager authentication,
            UserService users,
            SessionCookie cookie,
            PasswordResetService passwordReset) {
        this.authentication = authentication;
        this.users = users;
        this.cookie = cookie;
        this.passwordReset = passwordReset;
    }

    @PostMapping("/login")
    @Operation(summary = "Sign in and receive a session cookie")
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            UserPrincipal principal = (UserPrincipal) authentication
                    .authenticate(UsernamePasswordAuthenticationToken.unauthenticated(
                            request.email(), request.password()))
                    .getPrincipal();
            return signedIn(HttpStatus.OK, users.recordLogin(principal.getId()));
        } catch (BadCredentialsException e) {
            users.recordFailedLogin(request.email());
            throw e;
        }
    }

    @PostMapping("/register")
    @Operation(summary = "Create a borrower account and sign in")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return signedIn(HttpStatus.CREATED, users.register(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "Clear the session cookie")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie.clear()).build();
    }

    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Email a reset link, if the account exists")
    public void forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordReset.request(request.email());
    }

    @PostMapping("/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Choose a new password with the token from the email")
    public void resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordReset.reset(request.token(), request.newPassword());
    }

    private ResponseEntity<UserResponse> signedIn(HttpStatus status, User user) {
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, cookie.issue(user))
                .body(UserResponse.from(user));
    }
}
