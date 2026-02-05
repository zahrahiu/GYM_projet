package org.gym.microservice_security.config;


import org.gym.microservice_security.entities.Role;
import org.gym.microservice_security.entities.User;
import org.gym.microservice_security.repository.RoleRepository;
import org.gym.microservice_security.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(
            RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            System.out.println("🚀 Début de l'initialisation des données pour le GYM...");

            // Rôles spécifiques au GYM
            List<String> gymRoles = Arrays.asList(
                    "ADMIN",        // Administrateur système
                    "CLIENT",       // Client/membre du gym
                    "COACH",        // Entraîneur personnel
                    "VENDEUR"       // Vendeur de produits
            );

            // Créer les rôles s'ils n'existent pas
            for (String roleName : gymRoles) {
                if (roleRepository.findByName(roleName).isEmpty()) {
                    Role role = new Role();
                    role.setName(roleName);
                    role.setDescription("Rôle " + roleName.toLowerCase() + " du GYM");
                    roleRepository.save(role);
                    System.out.println("✅ Rôle créé : " + roleName);
                } else {
                    System.out.println("⚡ Rôle déjà existant : " + roleName);
                }
            }

            // Créer l'admin du GYM
            if (userRepository.findByEmail("admin@gym.com").isEmpty()) {
                User admin = new User();
                admin.setFirstName("Admin");
                admin.setLastName("GYM");
                admin.setEmail("admin@gym.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setActive(true);

                Role adminRole = roleRepository.findByName("ADMIN")
                        .orElseThrow(() -> new RuntimeException("Role ADMIN non trouvé!"));

                admin.getRoles().add(adminRole);
                userRepository.save(admin);

                System.out.println("✅ Admin GYM créé : admin@gym.com / admin123");
            }

            // Créer un coach test
            if (userRepository.findByEmail("coach@gym.com").isEmpty()) {
                User coach = new User();
                coach.setFirstName("Coach");
                coach.setLastName("Test");
                coach.setEmail("coach@gym.com");
                coach.setPassword(passwordEncoder.encode("coach123"));
                coach.setActive(true);

                Role coachRole = roleRepository.findByName("COACH")
                        .orElseThrow(() -> new RuntimeException("Role COACH non trouvé!"));

                coach.getRoles().add(coachRole);
                userRepository.save(coach);

                System.out.println("✅ Coach test créé : coach@gym.com / coach123");
            }

            // Créer un vendeur test
            if (userRepository.findByEmail("vendeur@gym.com").isEmpty()) {
                User vendeur = new User();
                vendeur.setFirstName("Vendeur");
                vendeur.setLastName("Test");
                vendeur.setEmail("vendeur@gym.com");
                vendeur.setPassword(passwordEncoder.encode("vendeur123"));
                vendeur.setActive(true);

                Role vendeurRole = roleRepository.findByName("VENDEUR")
                        .orElseThrow(() -> new RuntimeException("Role VENDEUR non trouvé!"));

                vendeur.getRoles().add(vendeurRole);
                userRepository.save(vendeur);

                System.out.println("✅ Vendeur test créé : vendeur@gym.com / vendeur123");
            }

            // Créer un client test
            if (userRepository.findByEmail("client@gym.com").isEmpty()) {
                User client = new User();
                client.setFirstName("Client");
                client.setLastName("Test");
                client.setEmail("client@gym.com");
                client.setPassword(passwordEncoder.encode("client123"));
                client.setActive(true);

                Role clientRole = roleRepository.findByName("CLIENT")
                        .orElseThrow(() -> new RuntimeException("Role CLIENT non trouvé!"));

                client.getRoles().add(clientRole);
                userRepository.save(client);

                System.out.println("✅ Client test créé : client@gym.com / client123");
            }

            System.out.println("🎉 Initialisation des données GYM terminée avec succès!");
        };
    }
}