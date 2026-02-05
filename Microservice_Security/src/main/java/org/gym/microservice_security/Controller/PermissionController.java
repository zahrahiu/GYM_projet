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
import org.gym.microservice_security.entities.PermissionEntity;
import org.gym.microservice_security.service.PermissionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/permissions")
@Tag(name = "Permissions", description = "API pour la gestion des permissions")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    @Operation(summary = "Créer une nouvelle permission", description = "Créer une nouvelle permission dans le système")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Permission créée"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "409", description = "Permission déjà existante")
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PermissionEntity> createPermission(
            @Parameter(description = "Nom de la permission", required = true, example = "MANAGE_SCHEDULE")
            @RequestParam String name,
            @Parameter(description = "Description de la permission", example = "Gérer l'emploi du temps")
            @RequestParam(required = false) String description) {

        PermissionEntity permission = permissionService.createPermission(name, description);
        return ResponseEntity.status(HttpStatus.CREATED).body(permission);
    }

    @Operation(summary = "Récupérer toutes les permissions", description = "Obtenir la liste de toutes les permissions")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des permissions")
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PermissionEntity>> getAllPermissions() {
        List<PermissionEntity> permissions = permissionService.getAllPermissions();
        return ResponseEntity.ok(permissions);
    }

    @Operation(summary = "Récupérer une permission par nom", description = "Obtenir les détails d'une permission spécifique")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Permission trouvée"),
            @ApiResponse(responseCode = "404", description = "Permission non trouvée")
    })
    @GetMapping("/{name}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PermissionEntity> getPermissionByName(@PathVariable String name) {
        PermissionEntity permission = permissionService.getPermissionByName(name);
        return ResponseEntity.ok(permission);
    }

    @Operation(summary = "Mettre à jour une permission", description = "Modifier les informations d'une permission")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Permission mise à jour"),
            @ApiResponse(responseCode = "404", description = "Permission non trouvée"),
            @ApiResponse(responseCode = "409", description = "Nom déjà utilisé")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PermissionEntity> updatePermission(
            @PathVariable Integer id,
            @RequestBody Map<String, String> updates) {

        String name = updates.get("name");
        String description = updates.get("description");

        PermissionEntity updatedPermission = permissionService.updatePermission(id, name, description);
        return ResponseEntity.ok(updatedPermission);
    }

    @Operation(summary = "Supprimer une permission", description = "Supprimer définitivement une permission")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Permission supprimée"),
            @ApiResponse(responseCode = "404", description = "Permission non trouvée"),
            @ApiResponse(responseCode = "409", description = "Permission utilisée par des rôles")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePermission(@PathVariable Integer id) {
        permissionService.deletePermission(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Initialiser les permissions du GYM", description = "Créer les permissions par défaut pour le GYM")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Permissions initialisées")
    })
    @PostMapping("/init")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> initPermissions() {
        permissionService.initGymPermissions();
        return ResponseEntity.ok(Map.of("message", "Permissions du GYM initialisées avec succès"));
    }

    @Operation(summary = "Vérifier si permission existe", description = "Vérifier si une permission existe par son nom")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vérification effectuée")
    })
    @GetMapping("/check/{name}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Boolean>> checkPermission(@PathVariable String name) {
        try {
            permissionService.getPermissionByName(name);
            return ResponseEntity.ok(Map.of("exists", true));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("exists", false));
        }
    }
}