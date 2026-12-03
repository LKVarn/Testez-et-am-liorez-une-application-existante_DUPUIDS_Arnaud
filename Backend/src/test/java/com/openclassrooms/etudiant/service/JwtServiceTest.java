package com.openclassrooms.etudiant.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.ArgumentCaptor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

@ExtendWith(SpringExtension.class)
public class JwtServiceTest {

    @Mock
    private JwtEncoder jwtEncoder;
    
    @Mock
    private JwtService jwtService;
    

    private UserDetails userDetails;

    @Test
    void shouldCreateWithEncoder() {
        JwtService jwtService = new JwtService(jwtEncoder);

        assertThat(jwtService).isNotNull();
    }

    @Test
    void shouldCreateWithNullEncoder() {
        JwtService jwtService = new JwtService(null);

        assertThat(jwtService).isNotNull();
    }
    

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(jwtEncoder);
        userDetails = new User("alice@exemple.fr", "secret", List.of());
    }
    
    @Test
    void generateTokenWithUserDetails() {
        Instant beforeCall = Instant.now();
        String expectedToken = "jwt-token-simule";

        Jwt encodedJwt = Jwt.withTokenValue(expectedToken)
                .header("alg", "HS256")
                .subject("alice@exemple.fr")
                .issuedAt(beforeCall)
                .expiresAt(beforeCall.plus(1, ChronoUnit.DAYS))
                .build();

        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(encodedJwt);

        String token = jwtService.generateToken(userDetails);

        assertThat(token).isEqualTo(expectedToken);

        ArgumentCaptor<JwtEncoderParameters> captor = ArgumentCaptor.forClass(JwtEncoderParameters.class);
        verify(jwtEncoder).encode(captor.capture());

        JwtEncoderParameters passedParams = captor.getValue();
        assertThat(passedParams.getJwsHeader().getAlgorithm()).isEqualTo(MacAlgorithm.HS256);
        assertThat(passedParams.getClaims().<String>getClaim("iss")).isEqualTo("self");
        assertThat(passedParams.getClaims().getSubject()).isEqualTo("alice@exemple.fr");
        assertThat(passedParams.getClaims().getIssuedAt()).isBetween(beforeCall, Instant.now());
        assertThat(passedParams.getClaims().getExpiresAt())
                .isAfterOrEqualTo(passedParams.getClaims().getIssuedAt().plus(1, ChronoUnit.DAYS));
    }
    
}
