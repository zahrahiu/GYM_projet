package org.gym.microservice_security;

import org.gym.microservice_security.config.RsaKeys;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;


@SpringBootApplication
@EnableConfigurationProperties(RsaKeys.class)
public class MicroserviceSecurityApplication {

    public static void main(String[] args) {
        SpringApplication.run(MicroserviceSecurityApplication.class, args);
    }


}