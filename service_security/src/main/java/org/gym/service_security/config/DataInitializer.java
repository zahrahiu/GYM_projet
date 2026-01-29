package org.gym.service_security.config;

import org.gym.service_security.entity.RoleEntity;
import org.gym.service_security.entity.UserEntity;
import org.gym.service_security.repository.RoleRepository;
import org.gym.service_security.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(
            RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            System.out.println("📦 Début de l'initialisation des données...");

            // ====== Roles ======
            List<String> roles = Arrays.asList("ADMIN", "CLIENT", "COACH", "SELLER");

            for (String roleName : roles) {
                if (roleRepository.findByName(roleName).isEmpty()) {
                    RoleEntity role = new RoleEntity();
                    role.setName(roleName);
                    roleRepository.save(role);
                    System.out.println("Role créé: " + roleName);
                } else {
                    System.out.println("Role déjà existant: " + roleName);
                }
            }

            // ====== Admin User ======
            String adminEmail = "admin@gym.com";
            if (userRepository.findByEmail(adminEmail).isEmpty()) {
                UserEntity admin = new UserEntity();
                admin.setFirstName("Admin");
                admin.setLastName("Admin");
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setActive(true);

                RoleEntity adminRole = roleRepository.findByName("ADMIN")
                        .orElseThrow(() -> new RuntimeException("Role ADMIN non trouvé!"));
                admin.setRoles(Set.of(adminRole));

                userRepository.save(admin);
                System.out.println("✅ Admin créé: " + adminEmail + " / admin123");
            } else {
                System.out.println("Admin déjà existant: " + adminEmail);
            }

            System.out.println("✅ Initialisation des données terminée!");
        };
    }
}
