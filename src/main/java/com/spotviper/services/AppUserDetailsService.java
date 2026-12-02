package com.spotviper.services;


import com.spotviper.repositories.UserRepository;
import com.spotviper.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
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
                // AuthUser carries the id so login doesn't need to re-fetch the user
                .map(user -> new AuthUser(
                        user.getId(),
                        user.getEmail(),
                        user.getPasswordHash(),
                        List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))))
                // DaoAuthenticationProvider hides this as BadCredentialsException (no user enumeration)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }
}
