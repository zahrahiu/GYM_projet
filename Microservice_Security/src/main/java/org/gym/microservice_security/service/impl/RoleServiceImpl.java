package org.gym.microservice_security.service.impl;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.gym.microservice_security.entities.PermissionEntity;
import org.gym.microservice_security.entities.Role;
import org.gym.microservice_security.repository.PermissionEntityRepository;
import org.gym.microservice_security.repository.RoleRepository;
import org.gym.microservice_security.service.RoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final PermissionEntityRepository permissionRepository;

    @PostConstruct
    public void initDefaultRoles() {
        // S'assurer que les rôles de base existent
        List<String> defaultRoles = Arrays.asList("ADMIN", "CLIENT", "COACH", "VENDEUR");

        for (String roleName : defaultRoles) {
            if (!roleRepository.existsByName(roleName)) {
                Role role = new Role();
                role.setName(roleName);
                role.setDescription("Rôle " + roleName + " du GYM");
                roleRepository.save(role);
            }
        }
    }

    @Override
    public Role createRole(String roleName, String description) {
        if (roleRepository.existsByName(roleName)) {
            throw new RuntimeException("Le rôle '" + roleName + "' existe déjà");
        }

        Role role = new Role();
        role.setName(roleName.toUpperCase());
        role.setDescription(description);

        return roleRepository.save(role);
    }

    @Override
    public Role getRoleByName(String roleName) {
        return roleRepository.findByName(roleName.toUpperCase())
                .orElseThrow(() -> new RuntimeException("Rôle non trouvé: " + roleName));
    }

    @Override
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    public Role updateRole(Integer id, String name, String description) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rôle non trouvé avec l'ID: " + id));

        // Vérifier si le nouveau nom existe déjà (sauf pour le rôle courant)
        if (name != null && !name.equals(role.getName())) {
            if (roleRepository.existsByName(name)) {
                throw new RuntimeException("Un rôle avec ce nom existe déjà: " + name);
            }
            role.setName(name.toUpperCase());
        }

        if (description != null) {
            role.setDescription(description);
        }

        return roleRepository.save(role);
    }

    @Override
    public void deleteRole(Integer id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rôle non trouvé avec l'ID: " + id));

        // Vérifier si le rôle est utilisé par des utilisateurs
        if (!role.getUsers().isEmpty()) {
            throw new RuntimeException(
                    "Impossible de supprimer le rôle '" + role.getName() +
                            "' car il est utilisé par " + role.getUsers().size() + " utilisateur(s)"
            );
        }

        // Vider les permissions avant de supprimer
        role.getPermissions().clear();
        roleRepository.save(role);

        roleRepository.delete(role);
    }

    @Override
    public void assignPermissionToRole(String roleName, String permissionName) {
        Role role = getRoleByName(roleName);
        PermissionEntity permission = permissionRepository.findByName(permissionName)
                .orElseThrow(() -> new RuntimeException("Permission non trouvée: " + permissionName));

        if (role.getPermissions().contains(permission)) {
            throw new RuntimeException("La permission '" + permissionName +
                    "' est déjà assignée au rôle '" + roleName + "'");
        }

        role.getPermissions().add(permission);
        roleRepository.save(role);
    }

    @Override
    public void removePermissionFromRole(String roleName, String permissionName) {
        Role role = getRoleByName(roleName);
        PermissionEntity permission = permissionRepository.findByName(permissionName)
                .orElseThrow(() -> new RuntimeException("Permission non trouvée: " + permissionName));

        if (!role.getPermissions().contains(permission)) {
            throw new RuntimeException("La permission '" + permissionName +
                    "' n'est pas assignée au rôle '" + roleName + "'");
        }

        role.getPermissions().remove(permission);
        roleRepository.save(role);
    }

    @Override
    public List<String> getRolePermissions(String roleName) {
        Role role = getRoleByName(roleName);
        return role.getPermissions().stream()
                .map(PermissionEntity::getName)
                .collect(Collectors.toList());
    }
}