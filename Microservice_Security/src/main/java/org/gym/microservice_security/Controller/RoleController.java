package org.gym.microservice_security.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.gym.microservice_security.entities.Role;
import org.gym.microservice_security.service.RoleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/roles")
@Tag(name = "Rôles", description = "API pour la gestion des rôles")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @Operation(summary = "Créer un nouveau rôle", description = "Créer un nouveau rôle dans le système")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Rôle créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "409", description = "Rôle déjà existant")
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Role> createRole(
            @Parameter(description = "Nom du rôle", required = true, example = "MANAGER")
            @RequestParam String name,
            @Parameter(description = "Description du rôle", example = "Responsable du GYM")
            @RequestParam(required = false) String description) {

        Role role = roleService.createRole(name, description);
        return ResponseEntity.status(HttpStatus.CREATED).body(role);
    }

    @Operation(summary = "Récupérer tous les rôles", description = "Obtenir la liste de tous les rôles")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des rôles")
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Role>> getAllRoles() {
        List<Role> roles = roleService.getAllRoles();
        return ResponseEntity.ok(roles);
    }

    @Operation(summary = "Récupérer un rôle par nom", description = "Obtenir les détails d'un rôle spécifique")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rôle trouvé"),
            @ApiResponse(responseCode = "404", description = "Rôle non trouvé")
    })
    @GetMapping("/{roleName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Role> getRoleByName(@PathVariable String roleName) {
        Role role = roleService.getRoleByName(roleName);
        return ResponseEntity.ok(role);
    }

    @Operation(summary = "Mettre à jour un rôle", description = "Modifier les informations d'un rôle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rôle mis à jour"),
            @ApiResponse(responseCode = "404", description = "Rôle non trouvé"),
            @ApiResponse(responseCode = "409", description = "Nom déjà utilisé")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Role> updateRole(
            @PathVariable Integer id,
            @RequestBody Map<String, String> updates) {

        String name = updates.get("name");
        String description = updates.get("description");

        Role updatedRole = roleService.updateRole(id, name, description);
        return ResponseEntity.ok(updatedRole);
    }

    @Operation(summary = "Supprimer un rôle", description = "Supprimer définitivement un rôle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Rôle supprimé"),
            @ApiResponse(responseCode = "404", description = "Rôle non trouvé"),
            @ApiResponse(responseCode = "409", description = "Rôle utilisé par des utilisateurs")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRole(@PathVariable Integer id) {
        roleService.deleteRole(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Assigner une permission à un rôle", description = "Ajouter une permission à un rôle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Permission assignée"),
            @ApiResponse(responseCode = "404", description = "Rôle ou permission non trouvé"),
            @ApiResponse(responseCode = "409", description = "Permission déjà assignée")
    })
    @PostMapping("/{roleName}/permissions/{permissionName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> assignPermissionToRole(
            @PathVariable String roleName,
            @PathVariable String permissionName) {

        roleService.assignPermissionToRole(roleName, permissionName);
        return ResponseEntity.ok(Map.of("message",
                "Permission '" + permissionName + "' assignée au rôle '" + roleName + "'"));
    }

    @Operation(summary = "Retirer une permission d'un rôle", description = "Retirer une permission d'un rôle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Permission retirée"),
            @ApiResponse(responseCode = "404", description = "Rôle ou permission non trouvé"),
            @ApiResponse(responseCode = "400", description = "Permission non assignée")
    })
    @DeleteMapping("/{roleName}/permissions/{permissionName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> removePermissionFromRole(
            @PathVariable String roleName,
            @PathVariable String permissionName) {

        roleService.removePermissionFromRole(roleName, permissionName);
        return ResponseEntity.ok(Map.of("message",
                "Permission '" + permissionName + "' retirée du rôle '" + roleName + "'"));
    }

    @Operation(summary = "Liste des permissions d'un rôle", description = "Obtenir toutes les permissions assignées à un rôle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des permissions"),
            @ApiResponse(responseCode = "404", description = "Rôle non trouvé")
    })
    @GetMapping("/{roleName}/permissions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<String>> getRolePermissions(@PathVariable String roleName) {
        List<String> permissions = roleService.getRolePermissions(roleName);
        return ResponseEntity.ok(permissions);
    }
}