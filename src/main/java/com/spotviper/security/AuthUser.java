package com.spotviper.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;
import java.util.UUID;

/**
 * Login-time principal that also carries the user's id, so {@code AuthService.login} can put the id
 * in the JWT {@code sub} without a second database lookup after the password check.
 */
@Getter
public class AuthUser extends User {

    private final UUID id;

    public AuthUser(UUID id, String email, String passwordHash, Collection<? extends GrantedAuthority> authorities) {
        super(email, passwordHash, authorities);
        this.id = id;
    }
}
