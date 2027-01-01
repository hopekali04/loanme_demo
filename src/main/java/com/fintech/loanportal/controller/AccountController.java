package com.fintech.loanportal.controller;

import com.fintech.loanportal.dto.ChangePasswordRequest;
import com.fintech.loanportal.dto.UpdateProfileRequest;
import com.fintech.loanportal.dto.UserResponse;
import com.fintech.loanportal.entity.User;
import com.fintech.loanportal.security.CurrentUser;
import com.fintech.loanportal.security.SessionCookie;
import com.fintech.loanportal.security.UserPrincipal;
import com.fintech.loanportal.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account")
@Tag(name = "Account")
public class AccountController {

    private final UserService users;
    private final SessionCookie cookie;

    public AccountController(UserService users, SessionCookie cookie) {
        this.users = users;
        this.cookie = cookie;
    }

    @GetMapping
    @Operation(summary = "Get the signed-in user")
    public UserResponse get(@CurrentUser UserPrincipal principal) {
        return UserResponse.from(users.get(principal.getId()));
    }

    @PutMapping
    @Operation(summary = "Update name and phone number")
    public UserResponse update(
            @Valid @RequestBody UpdateProfileRequest request, @CurrentUser UserPrincipal principal) {
        return UserResponse.from(users.updateProfile(principal.getId(), request));
    }

    @PutMapping("/password")
    @Operation(summary = "Change the password and sign out every other session")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request, @CurrentUser UserPrincipal principal) {
        User user = users.changePassword(principal.getId(), request);
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie.issue(user)).build();
    }
}
