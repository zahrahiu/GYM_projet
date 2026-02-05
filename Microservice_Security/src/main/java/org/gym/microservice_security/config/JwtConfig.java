package org.gym.microservice_security.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.security.interfaces.RSAPublicKey;

@Configuration
public class JwtConfig {

    @Value("${jwt.access-token.expiration}")
    private Long accessTokenExpiration;

    @Bean
    public JwtDecoder jwtDecoder(RsaKeys rsaKeys) {
        return NimbusJwtDecoder.withPublicKey(rsaKeys.publicKey()).build();
    }

    public Long getAccessTokenExpiration() {
        return accessTokenExpiration;
    }
}
