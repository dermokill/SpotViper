package com.spotviper.services;


import com.spotviper.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Used ONLY during login by DaoAuthenticationProvider (password check).
 * Not called on regular requests: those trust the signed JWT claims instead.
 */
@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .map(user -> User.withUsername(user.getEmail())
                        .password(user.getPasswordHash())
                        .roles(user.getRole().name()) // -> ROLE_USER / ROLE_ADMIN (real roles this time)
                        .build())
                // DaoAuthenticationProvider hides this as BadCredentialsException (no user enumeration)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }
}
