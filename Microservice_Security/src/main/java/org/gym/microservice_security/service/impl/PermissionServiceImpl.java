package org.gym.microservice_security.service.impl;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.gym.microservice_security.entities.PermissionEntity;
import org.gym.microservice_security.repository.PermissionEntityRepository;
import org.gym.microservice_security.service.PermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionEntityRepository permissionRepository;

    @PostConstruct
    public void initGymPermissions() {
        List<String> gymPermissions = Arrays.asList(
                // Permissions ADMIN
                "MANAGE_USERS", "Gérer les utilisateurs",
                "MANAGE_ROLES", "Gérer les rôles",
                "MANAGE_PERMISSIONS", "Gérer les permissions",
                "VIEW_STATS", "Voir les statistiques",
                "MANAGE_SUBSCRIPTIONS", "Gérer les abonnements",
                "MANAGE_COACHES", "Gérer les coachs",
                "MANAGE_PRODUCTS", "Gérer les produits",
                "VIEW_FINANCES", "Voir les finances",

                // Permissions COACH
                "MANAGE_CLIENT_PROGRAMS", "Gérer les programmes clients",
                "VIEW_CLIENT_STATS", "Voir les statistiques clients",
                "SCHEDULE_SESSIONS", "Planifier les sessions",
                "MANAGE_WORKOUT_PLANS", "Gérer les plans d'entraînement",
                "VIEW_CLIENT_SCHEDULE", "Voir l'emploi du temps des clients",

                // Permissions VENDEUR
                "PROCESS_SALES", "Traiter les ventes",
                "VIEW_INVENTORY", "Voir l'inventaire",
                "MANAGE_PROMOTIONS", "Gérer les promotions",
                "VIEW_SALES_STATS", "Voir les statistiques de vente",
                "PROCESS_REFUNDS", "Traiter les remboursements",

                // Permissions CLIENT
                "BOOK_SESSIONS", "Réserver des sessions",
                "VIEW_PROGRESS", "Voir sa progression",
                "BUY_PRODUCTS", "Acheter des produits",
                "VIEW_SCHEDULE", "Voir son emploi du temps",
                "CANCEL_BOOKINGS", "Annuler ses réservations"
        );

        // Créer les permissions par paires (nom, description)
        for (int i = 0; i < gymPermissions.size(); i += 2) {
            String name = gymPermissions.get(i);
            String description = gymPermissions.get(i + 1);

            if (!permissionRepository.existsByName(name)) {
                PermissionEntity permission = new PermissionEntity();
                permission.setName(name);
                permission.setDescription(description);
                permissionRepository.save(permission);
            }
        }
    }

    @Override
    public PermissionEntity createPermission(String name, String description) {
        if (permissionRepository.existsByName(name)) {
            throw new RuntimeException("La permission '" + name + "' existe déjà");
        }

        PermissionEntity permission = new PermissionEntity();
        permission.setName(name.toUpperCase());
        permission.setDescription(description);

        return permissionRepository.save(permission);
    }

    @Override
    public List<PermissionEntity> getAllPermissions() {
        return permissionRepository.findAll();
    }

    @Override
    public PermissionEntity getPermissionByName(String name) {
        return permissionRepository.findByName(name.toUpperCase())
                .orElseThrow(() -> new RuntimeException("Permission non trouvée: " + name));
    }

    @Override
    public PermissionEntity updatePermission(Integer id, String name, String description) {
        PermissionEntity permission = permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Permission non trouvée avec l'ID: " + id));

        // Vérifier si le nouveau nom existe déjà (sauf pour la permission courante)
        if (name != null && !name.equals(permission.getName())) {
            if (permissionRepository.existsByName(name)) {
                throw new RuntimeException("Une permission avec ce nom existe déjà: " + name);
            }
            permission.setName(name.toUpperCase());
        }

        if (description != null) {
            permission.setDescription(description);
        }

        return permissionRepository.save(permission);
    }

    @Override
    public void deletePermission(Integer id) {
        PermissionEntity permission = permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Permission non trouvée avec l'ID: " + id));

        // Vérifier si la permission est utilisée par des rôles
        if (!permission.getRoles().isEmpty()) {
            throw new RuntimeException(
                    "Impossible de supprimer la permission '" + permission.getName() +
                            "' car elle est utilisée par " + permission.getRoles().size() + " rôle(s)"
            );
        }

        permissionRepository.delete(permission);
    }
}