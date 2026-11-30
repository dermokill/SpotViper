package com.spotviper.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

/**
 * Everything JWT-related, using Spring Security's native JOSE support (Nimbus) instead of jjwt.
 * <ul>
 *   <li>{@link JwtEncoder}  — used by {@code TokenService} to <b>issue</b> tokens at login/register.</li>
 *   <li>{@link JwtDecoder}  — used by the resource server's {@code BearerTokenAuthenticationFilter}
 *       to <b>verify</b> tokens on every request (signature + exp/nbf + iss).</li>
 *   <li>{@link JwtAuthenticationConverter} — turns the verified {@code Jwt} into an
 *       {@code Authentication} whose authorities come from the {@code roles} claim.</li>
 * </ul>
 */
@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class JwtConfig {

    public static final String ROLES_CLAIM = "roles";
    private static final int MIN_HS256_KEY_BYTES = 32;

    @Bean
    SecretKey jwtSecretKey(JwtProperties props) {
        byte[] keyBytes = Base64.getDecoder().decode(props.secret());
        if (keyBytes.length < MIN_HS256_KEY_BYTES) {
            throw new IllegalStateException("app.jwt.secret must be Base64 of at least 32 bytes for HS256");
        }
        return new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey key) {
        // Security 7 builder (replaces new NimbusJwtEncoder(new ImmutableSecret<>(key)))
        return NimbusJwtEncoder.withSecretKey(key)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey key, JwtProperties props) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        // Default validators (exp, nbf with 60s clock skew) + issuer must match ours
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(props.issuer()));
        return decoder;
    }

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        // Default reads "scope"/"scp" with prefix "SCOPE_"; we use our own "roles" claim -> ROLE_USER / ROLE_ADMIN
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName(ROLES_CLAIM);
        authorities.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }
}