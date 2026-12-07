package io.github.Mishaa105.price_tracker.service.auth;

import io.github.Mishaa105.price_tracker.config.Config;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {
    private static final String USER_ID = UUID.randomUUID().toString();
    private static final byte[] SIGNING_KEY = new byte[32];

    private final JwtService jwtService = serviceWithKey(SIGNING_KEY);

    @Test
    void generatedTokenContainsSubjectRoleAndFifteenMinuteLifetime() {
        String token = jwtService.generateJwt(USER_ID, "ADMIN");

        Claims claims = jwtService.validateToken(token);

        assertThat(claims.getSubject()).isEqualTo(USER_ID);
        assertThat(claims.get("role", String.class)).isEqualTo("ADMIN");
        assertThat(Duration.between(claims.getIssuedAt().toInstant(), claims.getExpiration().toInstant()))
                .isEqualTo(Duration.ofMinutes(15));
    }

    @Test
    void validateTokenRejectsDifferentSignature() {
        byte[] otherKey = SIGNING_KEY.clone();
        otherKey[0] = 1;
        String token = serviceWithKey(otherKey).generateJwt(USER_ID, "USER");

        assertThatThrownBy(() -> jwtService.validateToken(token))
                .isInstanceOf(SignatureException.class);
    }

    @Test
    void validateTokenRejectsExpiredToken() {
        String token = Jwts.builder()
                .subject(USER_ID)
                .expiration(Date.from(Instant.parse("2000-01-01T00:00:00Z")))
                .signWith(Keys.hmacShaKeyFor(SIGNING_KEY))
                .compact();

        assertThatThrownBy(() -> jwtService.validateToken(token))
                .isInstanceOf(ExpiredJwtException.class);
    }

    private static JwtService serviceWithKey(byte[] key) {
        String encodedKey = Base64.getEncoder().encodeToString(key);
        return new JwtService(new Config(new Config.Playstation("https://example.com"), new Config.Jwt(encodedKey)));
    }
}
