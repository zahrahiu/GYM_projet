package org.gym.users_service;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.gym.users_service.config.RsaKeys;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
@OpenAPIDefinition(
        info = @Info(
                title = "Microservice de Gestion du Staff - GYM",
                description = "API pour la gestion des profils du staff du GYM",
                version = "1.0.0",
                contact = @Contact(
                        name = "GYM Team",
                        email = "support@gym.com"
                )
        ),
        servers = {
                @Server(
                        url = "http://localhost:8083",
                        description = "Serveur de développement GYM"
                )
        }
)
@SpringBootApplication
@EnableConfigurationProperties(RsaKeys.class)

public class UsersServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UsersServiceApplication.class, args);
    }

}
