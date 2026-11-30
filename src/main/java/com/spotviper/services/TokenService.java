package com.spotviper.services;


import com.spotviper.config.JwtConfig;
import com.spotviper.config.JwtProperties;
import com.spotviper.serviceInterfaces.ITokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TokenService implements ITokenService {

    // NimbusJwtEncoder defaults the header to RS256; HMAC keys need HS256 explicitly
    private static final JwsHeader HS256_HEADER = JwsHeader.with(MacAlgorithm.HS256).build();

    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;

    /**
     * @param subject principal name, read back with {@code jwt.getSubject()} / {@code authentication.getName()}
     * @param roles   role names WITHOUT the "ROLE_" prefix (e.g. "USER", "ADMIN")
     */
    @Override
    public String issueAccessToken(String subject, Collection<String> roles) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .issuedAt(now)
                .expiresAt(now.plus(jwtProperties.accessTokenTtl()))
                .subject(subject)
                .claim(JwtConfig.ROLES_CLAIM, List.copyOf(roles))
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(HS256_HEADER, claims)).getTokenValue();
    }
}
