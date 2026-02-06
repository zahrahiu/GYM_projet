package org.gym.users_service.service;

import org.gym.users_service.dto.StaffProfileRequest;
import org.gym.users_service.dto.StaffProfileResponse;
import org.gym.users_service.entities.ProfileStatus;
import org.gym.users_service.entities.StaffRole;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

public interface StaffProfileService {

    // Créer un profil staff
    StaffProfileResponse createStaffProfile(Integer userId, String nom, String prenom,
                                            String email, StaffProfileRequest request);

    // Mettre à jour un profil staff
    StaffProfileResponse updateStaffProfile(Integer userId, StaffProfileRequest request);

    // Récupérer un profil staff
    StaffProfileResponse getStaffProfileById(Integer userId);

    // Récupérer tous les profils staff
    List<StaffProfileResponse> getAllStaffProfiles(Jwt jwt);

    // Supprimer un profil staff
    void deleteStaffProfile(Integer userId);

    // Changer le status
    StaffProfileResponse changeProfileStatus(Integer userId, String status, Integer adminId,
                                             String rejectionReason);

    // Mettre à jour le rôle
    void updateStaffRole(Integer userId, StaffRole role);

    // Mettre à jour le status
    void updateProfileStatus(Integer userId, ProfileStatus status);

    // Statistiques
    Long countByRole(StaffRole role);

    // Trouver par rôle
    List<StaffProfileResponse> getStaffByRole(StaffRole role);

    // Mettre à jour les statistiques
    void updateStaffStats(Integer userId, Integer clientsAdded, Double satisfactionScore);
}