package com.library.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users")
public class UserController {
    record RoleRequest(@NotNull AppUser.Role role) {}
    record UserResponse(Long id, String username, String role) {}

    private final AppUserRepository users;

    public UserController(AppUserRepository users) {
        this.users = users;
    }

    // list all users, without passwords
    @GetMapping
    public Page<UserResponse> list(Pageable pageable) {
        return users.findAll(pageable)
                .map(u -> new UserResponse(u.getId(), u.getUsername(), u.getRole().name()));
    }

    // change a user's role, but not your own
    @PutMapping("/{id}/role")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeRole(@PathVariable Long id, @Valid @RequestBody RoleRequest request,
                           @AuthenticationPrincipal Jwt jwt) {
        AppUser user = users.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (user.getUsername().equals(jwt.getSubject())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You cannot change your own role");
        }
        user.setRole(request.role());
        users.save(user);
    }
}