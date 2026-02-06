package org.gym.users_service.service.impl;

import org.gym.users_service.dto.StaffProfileRequest;
import org.gym.users_service.dto.StaffProfileResponse;
import org.gym.users_service.entities.ProfileStatus;
import org.gym.users_service.entities.StaffProfile;
import org.gym.users_service.entities.StaffRole;
import org.gym.users_service.mapper.StaffProfileMapper;
import org.gym.users_service.repository.StaffProfileRepository;
import org.gym.users_service.service.StaffProfileService;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class StaffProfileServiceImpl implements StaffProfileService {

    private final StaffProfileRepository repository;
    private final StaffProfileMapper mapper;

    public StaffProfileServiceImpl(StaffProfileRepository repository, StaffProfileMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public StaffProfileResponse createStaffProfile(Integer userId, String nom, String prenom,
                                                   String email, StaffProfileRequest request) {
        if (repository.existsByUserId(userId)) {
            throw new RuntimeException("Le profil staff existe déjà pour cet utilisateur.");
        }

        StaffProfile profile = mapper.requestToEntity(request, userId, nom, prenom, email);
        profile.setNom(nom);
        profile.setPrenom(prenom);
        profile.setEmail(email);

        if (profile.getStaffRole() == null) {
            profile.setStaffRole(StaffRole.DEFAULT);
        }

        if (profile.getSpecialite() == null || profile.getSpecialite().isBlank()) {
            profile.setSpecialite("Général");
        }

        profile.setCreatedAt(LocalDateTime.now());
        repository.save(profile);

        return mapper.entityToResponse(profile);
    }

    @Override
    public StaffProfileResponse updateStaffProfile(Integer userId, StaffProfileRequest request) {
        StaffProfile profile = repository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Profil staff non trouvé."));

        mapper.updateEntity(profile, request);
        profile.setUpdatedAt(LocalDateTime.now());
        repository.save(profile);

        return mapper.entityToResponse(profile);
    }

    @Override
    public StaffProfileResponse getStaffProfileById(Integer userId) {
        StaffProfile profile = repository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Profil staff non trouvé."));
        return mapper.entityToResponse(profile);
    }

    @Override
    public List<StaffProfileResponse> getAllStaffProfiles(Jwt jwt) {
        List<String> roles = jwt.getClaim("roles");

        // ADMIN voit tout
        if (roles.contains("ADMIN")) {
            return repository.findAll().stream()
                    .map(mapper::entityToResponse)
                    .collect(Collectors.toList());
        }

        // MANAGER voit tout le staff sauf autres managers/admins
        if (roles.contains("MANAGER")) {
            return repository.findAll().stream()
                    .filter(profile ->
                            profile.getStaffRole() == StaffRole.COACH ||
                                    profile.getStaffRole() == StaffRole.VENDEUR ||
                                    profile.getStaffRole() == StaffRole.RECEPTIONNISTE ||
                                    profile.getStaffRole() == StaffRole.MAINTENANCE)
                    .map(mapper::entityToResponse)
                    .collect(Collectors.toList());
        }

        // COACH voit les autres coaches
        if (roles.contains("COACH")) {
            return repository.findByStaffRole(StaffRole.COACH).stream()
                    .map(mapper::entityToResponse)
                    .collect(Collectors.toList());
        }

        // VENDEUR voit les autres vendeurs
        if (roles.contains("VENDEUR")) {
            return repository.findByStaffRole(StaffRole.VENDEUR).stream()
                    .map(mapper::entityToResponse)
                    .collect(Collectors.toList());
        }

        return List.of();
    }

    @Override
    public void deleteStaffProfile(Integer userId) {
        if (!repository.existsById(userId)) {
            throw new RuntimeException("Profil staff non trouvé.");
        }
        repository.deleteById(userId);
    }

    @Override
    public StaffProfileResponse changeProfileStatus(Integer userId, String status,
                                                    Integer adminId, String rejectionReason) {
        StaffProfile profile = repository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Profil staff non trouvé."));

        ProfileStatus newStatus;
        try {
            newStatus = ProfileStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Status invalide.");
        }

        profile.setStatus(newStatus);

        if (newStatus == ProfileStatus.VALIDATED) {
            profile.setValidatedAt(LocalDateTime.now());
            profile.setValidatedBy(adminId);
            profile.setRejectionReason(null);
        } else if (newStatus == ProfileStatus.REJECTED) {
            profile.setRejectionReason(rejectionReason);
            profile.setValidatedAt(LocalDateTime.now());
            profile.setValidatedBy(adminId);
        }

        profile.setUpdatedAt(LocalDateTime.now());
        repository.save(profile);

        return mapper.entityToResponse(profile);
    }

    @Override
    public void updateStaffRole(Integer userId, StaffRole role) {
        StaffProfile profile = repository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Profil staff non trouvé"));
        profile.setStaffRole(role);
        profile.setUpdatedAt(LocalDateTime.now());
        repository.save(profile);
    }

    @Override
    public void updateProfileStatus(Integer userId, ProfileStatus status) {
        StaffProfile profile = repository.findByUserId(userId);
        if (profile == null) {
            throw new RuntimeException("Profil staff introuvable");
        }
        profile.setStatus(status);
        repository.save(profile);
    }

    @Override
    public Long countByRole(StaffRole role) {
        return repository.findByStaffRole(role).stream().count();
    }

    @Override
    public List<StaffProfileResponse> getStaffByRole(StaffRole role) {
        return repository.findByStaffRole(role).stream()
                .map(mapper::entityToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void updateStaffStats(Integer userId, Integer clientsAdded, Double satisfactionScore) {
        StaffProfile profile = repository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Profil staff non trouvé"));

        if (clientsAdded != null) {
            profile.setNombreClients(profile.getNombreClients() + clientsAdded);
        }

        if (satisfactionScore != null) {
            // Mettre à jour la moyenne de satisfaction
            Double currentScore = profile.getTauxSatisfaction();
            Integer totalClients = profile.getNombreClients();

            if (totalClients > 0) {
                Double newScore = ((currentScore * (totalClients - 1)) + satisfactionScore) / totalClients;
                profile.setTauxSatisfaction(newScore);
            } else {
                profile.setTauxSatisfaction(satisfactionScore);
            }
        }

        repository.save(profile);
    }
}