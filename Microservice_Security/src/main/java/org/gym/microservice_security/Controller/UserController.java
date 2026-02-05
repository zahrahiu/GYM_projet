package org.gym.microservice_security.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.gym.microservice_security.dto.RefreshTokenRequestDTO;
import org.gym.microservice_security.dto.UserRequestDTO;
import org.gym.microservice_security.dto.UserResponseDTO;
import org.gym.microservice_security.entities.PermissionEntity;
import org.gym.microservice_security.entities.RefreshToken;
import org.gym.microservice_security.entities.Role;
import org.gym.microservice_security.entities.User;
import org.gym.microservice_security.mapper.UserMapper;
import org.gym.microservice_security.repository.UserRepository;
import org.gym.microservice_security.service.UserService;
import org.gym.microservice_security.service.impl.RefreshTokenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Utilisateurs", description = "API pour la gestion des utilisateurs du GYM")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    private final UserRepository userRepository;
    private final RefreshTokenService refreshTokenService;
    private final UserMapper userMapper;

    // ==================== AUTHENTIFICATION ====================

    @Operation(summary = "Inscription d'un nouveau client", description = "Permet à un nouveau client de s'inscrire")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "409", description = "Email déjà utilisé")
    })
    @PostMapping("/register/client")
    public ResponseEntity<UserResponseDTO> registerClient(@Valid @RequestBody UserRequestDTO request) {
        // Forcer le rôle CLIENT
        request.setRoles(Set.of("CLIENT"));
        UserResponseDTO response = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Connexion", description = "Authentification d'un utilisateur")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Connexion réussie"),
            @ApiResponse(responseCode = "401", description = "Identifiants incorrects")
    })
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody UserRequestDTO request) {
        try {
            // Authentification
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            // Récupérer l'utilisateur
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            // Préparer les claims JWT
            Instant now = Instant.now();
            Set<String> roles = user.getRoles().stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet());

            Set<String> permissions = user.getRoles().stream()
                    .flatMap(role -> role.getPermissions().stream())
                    .map(PermissionEntity::getName)
                    .collect(Collectors.toSet());

            String authorities = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.joining(" "));

            JwtClaimsSet claims = JwtClaimsSet.builder()
                    .issuer("gym-security-service")
                    .issuedAt(now)
                    .expiresAt(now.plus(1, ChronoUnit.HOURS))
                    .subject(user.getEmail())
                    .claim("userId", user.getId())
                    .claim("email", user.getEmail())
                    .claim("firstName", user.getFirstName())
                    .claim("lastName", user.getLastName())
                    .claim("roles", roles)
                    .claim("permissions", permissions)
                    .claim("authorities", authorities)
                    .claim("type", "access")
                    .build();

            // Générer les tokens
            String accessToken = jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

            // Préparer la réponse
            Map<String, Object> response = new HashMap<>();
            response.put("user", userMapper.toDto(user));
            response.put("accessToken", accessToken);
            response.put("refreshToken", refreshToken.getToken());
            response.put("tokenType", "Bearer");
            response.put("expiresIn", 3600);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Identifiants incorrects", "message", e.getMessage()));
        }
    }

    @Operation(summary = "Rafraîchir le token", description = "Obtenir un nouveau access token avec un refresh token valide")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token rafraîchi avec succès"),
            @ApiResponse(responseCode = "401", description = "Refresh token invalide")
    })
    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refresh(@Valid @RequestBody RefreshTokenRequestDTO request) {
        try {
            RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(request.getRefreshToken());
            User user = refreshToken.getUser();

            // Générer un nouveau access token
            Instant now = Instant.now();
            Set<String> roles = user.getRoles().stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet());

            Set<String> permissions = user.getRoles().stream()
                    .flatMap(role -> role.getPermissions().stream())
                    .map(PermissionEntity::getName)
                    .collect(Collectors.toSet());

            JwtClaimsSet claims = JwtClaimsSet.builder()
                    .issuer("gym-security-service")
                    .issuedAt(now)
                    .expiresAt(now.plus(1, ChronoUnit.HOURS))
                    .subject(user.getEmail())
                    .claim("userId", user.getId())
                    .claim("email", user.getEmail())
                    .claim("firstName", user.getFirstName())
                    .claim("lastName", user.getLastName())
                    .claim("roles", roles)
                    .claim("permissions", permissions)
                    .claim("type", "access")
                    .build();

            String newAccessToken = jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();

            // Révoquer l'ancien refresh token et créer un nouveau
            refreshTokenService.revokeRefreshToken(refreshToken.getToken());
            RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user.getId());

            // Préparer la réponse
            Map<String, Object> response = new HashMap<>();
            response.put("accessToken", newAccessToken);
            response.put("refreshToken", newRefreshToken.getToken());
            response.put("tokenType", "Bearer");
            response.put("expiresIn", 3600);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Refresh token invalide", "message", e.getMessage()));
        }
    }

    @Operation(summary = "Déconnexion", description = "Révoquer le refresh token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Déconnexion réussie"),
            @ApiResponse(responseCode = "400", description = "Erreur lors de la déconnexion")
    })
    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, String>> logout(@Valid @RequestBody RefreshTokenRequestDTO request) {
        try {
            refreshTokenService.revokeRefreshToken(request.getRefreshToken());
            return ResponseEntity.ok(Map.of("message", "Déconnexion réussie"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Erreur lors de la déconnexion", "message", e.getMessage()));
        }
    }

    // ==================== GESTION DES UTILISATEURS ====================

    @Operation(summary = "Créer un utilisateur (Admin)", description = "Créer un nouvel utilisateur avec des rôles spécifiques")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Utilisateur créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserRequestDTO request) {
        UserResponseDTO response = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Récupérer tous les utilisateurs", description = "Récupérer la liste des utilisateurs selon les permissions")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée"),
            @ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers(@AuthenticationPrincipal Jwt jwt) {
        List<String> roles = jwt.getClaim("roles");

        if (roles.contains("ADMIN")) {
            return ResponseEntity.ok(userService.getAllUsers());
        } else if (roles.contains("COACH")) {
            return ResponseEntity.ok(userService.getUsersByRole("CLIENT"));
        } else if (roles.contains("VENDEUR")) {
            return ResponseEntity.ok(userService.getUsersByRole("CLIENT"));
        } else {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @Operation(summary = "Récupérer un utilisateur par ID", description = "Récupérer les détails d'un utilisateur")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Utilisateur trouvé"),
            @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé"),
            @ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(
            @PathVariable Integer id,
            @AuthenticationPrincipal Jwt jwt) {

        List<String> roles = jwt.getClaim("roles");
        Integer userId = jwt.getClaim("userId");

        // Un utilisateur ne peut voir que son propre profil, sauf ADMIN/COACH
        if (!roles.contains("ADMIN") && !roles.contains("COACH") && !id.equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        UserResponseDTO user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @Operation(summary = "Mettre à jour un utilisateur", description = "Mettre à jour les informations d'un utilisateur")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Utilisateur mis à jour"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(
            @PathVariable Integer id,
            @Valid @RequestBody UserRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {

        List<String> roles = jwt.getClaim("roles");
        Integer userId = jwt.getClaim("userId");

        // Un utilisateur ne peut mettre à jour que son propre profil, sauf ADMIN
        if (!roles.contains("ADMIN") && !id.equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        UserResponseDTO updatedUser = userService.updateUser(id, request);
        return ResponseEntity.ok(updatedUser);
    }

    @Operation(summary = "Modifier le statut d'un utilisateur", description = "Activer/désactiver un compte utilisateur")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statut mis à jour"),
            @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé"),
            @ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> updateUserStatus(
            @PathVariable Integer id,
            @RequestBody Map<String, Boolean> status) {

        Boolean active = status.get("active");
        if (active == null) {
            return ResponseEntity.badRequest().build();
        }

        UserResponseDTO updatedUser = userService.updateUserStatus(id, active);
        return ResponseEntity.ok(updatedUser);
    }

    @Operation(summary = "Assigner un rôle à un utilisateur", description = "Ajouter un rôle à un utilisateur")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rôle assigné"),
            @ApiResponse(responseCode = "404", description = "Utilisateur ou rôle non trouvé"),
            @ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    @PostMapping("/{userId}/roles/{roleName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> assignRoleToUser(
            @PathVariable Integer userId,
            @PathVariable String roleName) {

        UserResponseDTO updatedUser = userService.assignRoleToUser(userId, roleName);
        return ResponseEntity.ok(updatedUser);
    }

    @Operation(summary = "Supprimer un rôle d'un utilisateur", description = "Retirer un rôle d'un utilisateur")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rôle retiré"),
            @ApiResponse(responseCode = "404", description = "Utilisateur ou rôle non trouvé"),
            @ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    @DeleteMapping("/{userId}/roles/{roleName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> removeRoleFromUser(
            @PathVariable Integer userId,
            @PathVariable String roleName) {

        UserResponseDTO updatedUser = userService.removeRoleFromUser(userId, roleName);
        return ResponseEntity.ok(updatedUser);
    }

    @Operation(summary = "Supprimer un utilisateur", description = "Supprimer définitivement un utilisateur")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Utilisateur supprimé"),
            @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé"),
            @ApiResponse(responseCode = "403", description = "Non autorisé")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Vérifier si email existe", description = "Vérifier si un email est déjà utilisé")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vérification effectuée")
    })
    @GetMapping("/check-email/{email}")
    public ResponseEntity<Map<String, Boolean>> checkEmail(@PathVariable String email) {
        boolean exists = userService.existsByEmail(email);
        return ResponseEntity.ok(Map.of("exists", exists));
    }

    @Operation(summary = "Profil utilisateur", description = "Récupérer le profil de l'utilisateur connecté")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profil récupéré"),
            @ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    @GetMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponseDTO> getProfile(@AuthenticationPrincipal Jwt jwt) {
        String email = jwt.getSubject();
        UserResponseDTO user = userService.getUserByEmail(email);
        return ResponseEntity.ok(user);
    }
}