package com.spotviper.services;


import com.spotviper.entities.Artist;
import com.spotviper.entities.User;
import com.spotviper.entities.enums.Role;
import com.spotviper.exceptions.EmailAlreadyUsedException;
import com.spotviper.exceptions.UsernameAlreadyUsedException;
import com.spotviper.repositories.UserRepository;
import com.spotviper.requestsdto.LoginRequest;
import com.spotviper.requestsdto.RegisterArtistRequest;
import com.spotviper.requestsdto.RegisterUserRequest;
import com.spotviper.responsesdto.AuthResponse;
import com.spotviper.security.AuthUser;
import com.spotviper.serviceInterfaces.IAuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService implements IAuthService {

    private static final String ROLE_PREFIX = "ROLE_";

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    @Override
    @Transactional
    public AuthResponse registerUser(RegisterUserRequest request) {
        String email = normalize(request.email());
        String username = request.username().trim();
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }
        if (userRepository.existsByUsername(username)) {
            throw new UsernameAlreadyUsedException();
        }

        // Public signup is always a plain USER; ADMIN/ARTIST must never be self-assigned
        User user = new User(username, email,
                passwordEncoder.encode(request.password()),
                request.displayName(),
                Role.USER,
                request.avatarKey());
        User newUser = userRepository.save(user);
        log.debug("Registered user {} and id {}", newUser.getEmail(), newUser.getId());

        // No authenticationManager / SecurityContextHolder needed: the token IS the identity
        return new AuthResponse(tokenService.issueAccessToken(newUser.getId().toString(), List.of(newUser.getRole().name())));
    }

    @Override
    @Transactional
    public AuthResponse registerArtist(RegisterArtistRequest request) {

        String email = normalize(request.email());
        String username = request.username().trim();
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }
        if (userRepository.existsByUsername(username)) {
            throw new UsernameAlreadyUsedException();
        }

        // Sign up as an ARTIST role
        Artist artist = new Artist(username, email,
                passwordEncoder.encode(request.password()),
                request.displayName(),
                Role.ARTIST,
                request.avatarKey(),
                request.bio(),
                request.imageKey());

        return null;
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        // DaoAuthenticationProvider -> AppUserDetailsService + BCrypt check.
        // Throws BadCredentialsException (-> 401 in GlobalExceptionHandler) on failure.
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(normalize(request.email()), request.password()));
        // The principal is the AuthUser built by AppUserDetailsService: id is already loaded
        AuthUser principal = (AuthUser) authentication.getPrincipal();

        // Security 7 also adds a FACTOR_PASSWORD authority (MFA support): keep only real roles in the token
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith(ROLE_PREFIX))
                .map(authority -> authority.substring(ROLE_PREFIX.length()))
                .toList();

        // No SecurityContextHolder.setAuthentication(...): pointless in a stateless API
        return new AuthResponse(tokenService.issueAccessToken(principal.getId().toString(), roles));
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
