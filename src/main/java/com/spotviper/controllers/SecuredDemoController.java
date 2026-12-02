package com.spotviper.controllers;


import org.springframework.http.HttpStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class SecuredDemoController {

    // Any authenticated user. The principal is the decoded Jwt set by BearerTokenAuthenticationFilter.
    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
        List<String> authorities = SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        return Map.of(
                "userId", jwt.getSubject(), // sub = user id (stable, unlike email)
                "authorities", authorities,
                "issuedAt", jwt.getIssuedAt(),
                "expiresAt", jwt.getExpiresAt()
                //"issuer", jwt.getIssuer().getUserInfo()
        );
    }

}
