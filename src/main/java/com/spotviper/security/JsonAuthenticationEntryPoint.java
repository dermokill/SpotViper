package com.spotviper.security;

import com.spotviper.responsesdto.JsonResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

/**
 * 401 — called by ExceptionTranslationFilter / BearerTokenAuthenticationFilter when the request is
 * unauthenticated (no token, bad signature, expired, wrong issuer...).
 * Delegates to the built-in entry point so the RFC 6750 {@code WWW-Authenticate} header is kept,
 * then writes a JSON body.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final BearerTokenAuthenticationEntryPoint delegate = new BearerTokenAuthenticationEntryPoint();
    private final JsonMapper jsonMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        log.debug("401 on {} {}: {}", request.getMethod(), request.getRequestURI(), authException.getMessage());
        delegate.commence(request, response, authException);

        String message = authException instanceof InvalidBearerTokenException
                ? "Invalid or expired token"
                : "Authentication required";
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        jsonMapper.writeValue(response.getOutputStream(), new JsonResponse(message));
    }
}
