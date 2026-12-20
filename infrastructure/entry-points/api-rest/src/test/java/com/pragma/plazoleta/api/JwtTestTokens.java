package com.pragma.plazoleta.api;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

// HU-5: firma tokens como lo haría Usuarios en el login (sub = id, claim "rol"), con el secreto de pruebas.
// Plazoleta solo VALIDA tokens; en los tests necesitamos fabricarlos para simular a cada rol.
final class JwtTestTokens {

    static final String SECRET = "clave-secreta-de-pruebas-con-32-caracteres-o-mas";

    private JwtTestTokens() {
    }

    static String token(long userId, String rol) {
        NimbusJwtEncoder encoder = NimbusJwtEncoder.withSecretKey(
                new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256")).build();
        JwtClaimsSet claims = JwtClaimsSet.builder().subject(String.valueOf(userId)).claim("rol", rol).claim("correo", userId + "@correo.com")
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(3600)).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    static String bearer(long userId, String rol) {
        return "Bearer " + token(userId, rol);
    }
}
