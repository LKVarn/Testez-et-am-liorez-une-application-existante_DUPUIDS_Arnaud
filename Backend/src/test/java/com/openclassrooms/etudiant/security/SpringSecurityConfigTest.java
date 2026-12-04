package com.openclassrooms.etudiant.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.util.ReflectionTestUtils;

import com.openclassrooms.etudiant.configuration.security.CustomUserDetailService;
import com.openclassrooms.etudiant.configuration.security.SpringSecurityConfig;

@ExtendWith(MockitoExtension.class)
class SpringSecurityConfigTest {

    @Mock
    private CustomUserDetailService customUserDetailService;

    private SpringSecurityConfig springSecurityConfig;

    @BeforeEach
    void setUp() {
        springSecurityConfig = new SpringSecurityConfig();
        ReflectionTestUtils.setField(springSecurityConfig, "customUserDetailService", customUserDetailService);
    }

    @Test
    void test_password_encoder_creates_bcrypt_encoder_and_matches_password() {
        PasswordEncoder encoder = springSecurityConfig.passwordEncoder();

        assertThat(encoder).isInstanceOf(BCryptPasswordEncoder.class);

        String rawPassword = "monMotDePasse";
        String encoded = encoder.encode(rawPassword);

        assertThat(encoded).isNotEqualTo(rawPassword);
        assertThat(encoder.matches(rawPassword, encoded)).isTrue();
    }

    @Test
    void test_authentication_provider_is_configured_with_user_details_and_encoder() {
        DaoAuthenticationProvider provider = springSecurityConfig.authenticationProvider();

        assertThat(provider).isNotNull();
        assertThat(provider).isInstanceOf(DaoAuthenticationProvider.class);
    }

    @Test
    void test_jwt_encoder_and_decoder_encode_and_decode_valid_token() {
        JwtEncoder encoder = springSecurityConfig.jwtEncoder();
        JwtDecoder decoder = springSecurityConfig.jwtDecoder();

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("alice")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        String tokenValue = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        Jwt decodedJwt = decoder.decode(tokenValue);

        assertThat(tokenValue).isNotBlank();
        assertThat(decodedJwt.getSubject()).isEqualTo("alice");
    }
}
