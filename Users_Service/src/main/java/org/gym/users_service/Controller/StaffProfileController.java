package org.gym.users_service.Controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.gym.users_service.dto.StaffProfileRequest;
import org.gym.users_service.dto.StaffProfileResponse;
import org.gym.users_service.entities.ProfileStatus;
import org.gym.users_service.entities.StaffRole;
import org.gym.users_service.service.StaffProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Staff Profiles", description = "API pour la gestion des profils du staff du GYM")
@RestController
@RequestMapping("/api/v1/staff-profiles")
public class StaffProfileController {

    private final StaffProfileService service;

    public StaffProfileController(StaffProfileService service) {
        this.service = service;
    }

    @Operation(summary = "Créer un profil staff",
            description = "Créer un profil pour un membre du staff")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Profil créé"),
            @ApiResponse(responseCode = "409", description = "Profil déjà existant")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<StaffProfileResponse> createStaffProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody StaffProfileRequest request,
            @RequestParam(required = false) Integer userId) {

        Integer targetUserId = (userId != null) ? userId :
                ((Long) jwt.getClaim("userId")).intValue();

        String nom = jwt.getClaim("nom");
        String prenom = jwt.getClaim("prenom");
        String email = jwt.getClaim("email");

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createStaffProfile(targetUserId, nom, prenom, email, request));
    }

    @Operation(summary = "Mettre à jour mon profil",
            description = "Mettre à jour le profil du staff connecté")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profil mis à jour"),
            @ApiResponse(responseCode = "404", description = "Profil non trouvé")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'COACH', 'VENDEUR', 'MANAGER', 'RECEPTIONNISTE', 'MAINTENANCE')")
    @PutMapping("/me")
    public ResponseEntity<StaffProfileResponse> updateMyProfile(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody StaffProfileRequest request) {

        Integer userId = ((Long) jwt.getClaim("userId")).intValue();
        return ResponseEntity.ok(service.updateStaffProfile(userId, request));
    }

    @Operation(summary = "Récupérer mon profil",
            description = "Récupérer le profil du staff connecté")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profil récupéré"),
            @ApiResponse(responseCode = "404", description = "Profil non trouvé")
    })
    @PreAuthorize("hasAnyRole('ADMIN', 'COACH', 'VENDEUR', 'MANAGER', 'RECEPTIONNISTE', 'MAINTENANCE')")
    @GetMapping("/me")
    public ResponseEntity<StaffProfileResponse> getMyProfile(@AuthenticationPrincipal Jwt jwt) {
        Integer userId = ((Long) jwt.getClaim("userId")).intValue();
        String nom = jwt.getClaim("nom");
        String prenom = jwt.getClaim("prenom");
        String email = jwt.getClaim("email");

        List<String> roles = jwt.getClaim("roles");
        String mainRole = roles.get(0);
        StaffRole jwtRole = StaffRole.valueOf(mainRole);

        try {
            StaffProfileResponse profile = service.getStaffProfileById(userId);

            // Synchroniser le rôle
            if (profile.getStaffRole() != jwtRole) {
                service.updateStaffRole(userId, jwtRole);
                profile.setStaffRole(jwtRole);
            }

            // Mettre à jour le status si DRAFT
            if (profile.getStatus() == ProfileStatus.DRAFT) {
                profile.setStatus(ProfileStatus.ON_WORK);
                service.updateProfileStatus(userId, ProfileStatus.ON_WORK);
            }

            return ResponseEntity.ok(profile);

        } catch (RuntimeException e) {
            // Créer un profil si inexistant
            StaffProfileRequest request = new StaffProfileRequest();
            request.setStaffRole(jwtRole);

            return ResponseEntity.ok(service.createStaffProfile(
                    userId,
                    nom != null ? nom : "Inconnu",
                    prenom != null ? prenom : "Inconnu",
                    email,
                    request));
        }
    }

    @Operation(summary = "Déconnexion",
            description = "Mettre le statut à OUT_WORK lors de la déconnexion")
    @PostMapping("/logout")
    @PreAuthorize("hasAnyRole('COACH', 'VENDEUR', 'MANAGER', 'RECEPTIONNISTE', 'MAINTENANCE')")
    public ResponseEntity<String> logout(@AuthenticationPrincipal Jwt jwt) {
        Integer userId = ((Long) jwt.getClaim("userId")).intValue();
        service.updateProfileStatus(userId, ProfileStatus.OUT_WORK);
        return ResponseEntity.ok("Déconnexion réussie. Statut: OUT_WORK");
    }

    @Operation(summary = "Liste des profils staff",
            description = "Récupérer tous les profils selon les permissions")
    @ApiResponse(responseCode = "200", description = "Liste récupérée")
    @GetMapping
    public ResponseEntity<List<StaffProfileResponse>> getAllStaffProfiles(
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(service.getAllStaffProfiles(jwt));
    }

    @Operation(summary = "Supprimer un profil staff",
            description = "Supprimer un profil (Admin uniquement)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profil supprimé"),
            @ApiResponse(responseCode = "404", description = "Profil non trouvé")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{userId}")
    public ResponseEntity<String> deleteStaffProfile(@PathVariable Integer userId) {
        service.deleteStaffProfile(userId);
        return ResponseEntity.ok("Profil staff supprimé avec succès");
    }

    @Operation(summary = "Changer le statut d'un profil",
            description = "Valider/rejeter un profil staff (Admin uniquement)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statut mis à jour"),
            @ApiResponse(responseCode = "400", description = "Statut invalide"),
            @ApiResponse(responseCode = "404", description = "Profil non trouvé")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{userId}/status")
    public ResponseEntity<StaffProfileResponse> changeProfileStatus(
            @PathVariable Integer userId,
            @RequestParam String status,
            @RequestParam Integer adminId,
            @RequestParam(required = false) String rejectionReason) {

        return ResponseEntity.ok(service.changeProfileStatus(userId, status, adminId, rejectionReason));
    }

    @Operation(summary = "Récupérer les coaches",
            description = "Récupérer la liste des coaches")
    @GetMapping("/coaches")
    public ResponseEntity<List<StaffProfileResponse>> getCoaches() {
        return ResponseEntity.ok(service.getStaffByRole(StaffRole.COACH));
    }

    @Operation(summary = "Récupérer les vendeurs",
            description = "Récupérer la liste des vendeurs")
    @GetMapping("/vendeurs")
    public ResponseEntity<List<StaffProfileResponse>> getVendeurs() {
        return ResponseEntity.ok(service.getStaffByRole(StaffRole.VENDEUR));
    }

    @Operation(summary = "Mettre à jour les statistiques",
            description = "Mettre à jour les stats d'un staff")
    @PutMapping("/{userId}/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<String> updateStaffStats(
            @PathVariable Integer userId,
            @RequestParam(required = false) Integer clientsAdded,
            @RequestParam(required = false) Double satisfactionScore) {

        service.updateStaffStats(userId, clientsAdded, satisfactionScore);
        return ResponseEntity.ok("Statistiques mises à jour");
    }
}