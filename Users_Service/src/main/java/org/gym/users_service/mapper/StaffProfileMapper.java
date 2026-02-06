package org.gym.users_service.mapper;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.gym.users_service.dto.StaffProfileRequest;
import org.gym.users_service.dto.StaffProfileResponse;
import org.gym.users_service.entities.StaffProfile;
import org.springframework.stereotype.Component;

@Component
public class StaffProfileMapper {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public StaffProfile requestToEntity(StaffProfileRequest request, Integer userId, String nom, String prenom, String email) {
        StaffProfile profile = new StaffProfile();
        profile.setUserId(userId);
        profile.setNom(nom);
        profile.setPrenom(prenom);
        profile.setEmail(email);
        profile.setTelephone(request.getTelephone());
        profile.setAdresse(request.getAdresse());
        profile.setCin(request.getCin());
        profile.setDateNaissance(request.getDateNaissance());
        profile.setStaffRole(request.getStaffRole());
        profile.setSpecialite(request.getSpecialite());
        profile.setDateEmbauche(request.getDateEmbauche());
        profile.setSuperviseurId(request.getSuperviseurId());

        // Champs spécifiques GYM
        profile.setSalaire(request.getSalaire());
        profile.setCertification(request.getCertification());
        profile.setNiveauExperience(request.getNiveauExperience());
        profile.setHeuresTravailSemaine(request.getHeuresTravailSemaine());

        // Convertir array en String pour la base de données
        if (request.getSpecialisations() != null) {
            try {
                profile.setSpecialisations(objectMapper.writeValueAsString(request.getSpecialisations()));
            } catch (JsonProcessingException e) {
                profile.setSpecialisations(String.join(",", request.getSpecialisations()));
            }
        }

        profile.setDisponible(true);
        profile.setCreatedAt(java.time.LocalDateTime.now());
        return profile;
    }

    public StaffProfileResponse entityToResponse(StaffProfile profile) {
        StaffProfileResponse response = new StaffProfileResponse();
        response.setUserId(profile.getUserId());
        response.setNom(profile.getNom());
        response.setPrenom(profile.getPrenom());
        response.setEmail(profile.getEmail());
        response.setTelephone(profile.getTelephone());
        response.setAdresse(profile.getAdresse());
        response.setCin(profile.getCin());
        response.setDateNaissance(profile.getDateNaissance());
        response.setStaffRole(profile.getStaffRole());
        response.setSpecialite(profile.getSpecialite());
        response.setDateEmbauche(profile.getDateEmbauche());
        response.setSuperviseurId(profile.getSuperviseurId());
        response.setDisponible(profile.getDisponible());
        response.setStatus(profile.getStatus());

        // Champs spécifiques GYM
        response.setSalaire(profile.getSalaire());
        response.setCertification(profile.getCertification());
        response.setNiveauExperience(profile.getNiveauExperience());
        response.setHeuresTravailSemaine(profile.getHeuresTravailSemaine());

        // Convertir String en array
        if (profile.getSpecialisations() != null) {
            try {
                response.setSpecialisations(objectMapper.readValue(profile.getSpecialisations(), String[].class));
            } catch (JsonProcessingException e) {
                response.setSpecialisations(profile.getSpecialisations().split(","));
            }
        }

        response.setNombreClients(profile.getNombreClients());
        response.setTauxSatisfaction(profile.getTauxSatisfaction());
        response.setCreatedAt(profile.getCreatedAt());
        response.setUpdatedAt(profile.getUpdatedAt());
        response.setValidatedAt(profile.getValidatedAt());
        response.setValidatedBy(profile.getValidatedBy());
        response.setRejectionReason(profile.getRejectionReason());

        return response;
    }

    public void updateEntity(StaffProfile profile, StaffProfileRequest request) {
        if (request.getTelephone() != null) profile.setTelephone(request.getTelephone());
        if (request.getAdresse() != null) profile.setAdresse(request.getAdresse());
        if (request.getCin() != null) profile.setCin(request.getCin());
        if (request.getDateNaissance() != null) profile.setDateNaissance(request.getDateNaissance());
        if (request.getStaffRole() != null) profile.setStaffRole(request.getStaffRole());
        if (request.getSpecialite() != null) profile.setSpecialite(request.getSpecialite());
        if (request.getDateEmbauche() != null) profile.setDateEmbauche(request.getDateEmbauche());
        if (request.getSuperviseurId() != null) profile.setSuperviseurId(request.getSuperviseurId());

        // Champs spécifiques GYM
        if (request.getSalaire() != null) profile.setSalaire(request.getSalaire());
        if (request.getCertification() != null) profile.setCertification(request.getCertification());
        if (request.getNiveauExperience() != null) profile.setNiveauExperience(request.getNiveauExperience());
        if (request.getHeuresTravailSemaine() != null) profile.setHeuresTravailSemaine(request.getHeuresTravailSemaine());

        if (request.getSpecialisations() != null) {
            try {
                profile.setSpecialisations(objectMapper.writeValueAsString(request.getSpecialisations()));
            } catch (JsonProcessingException e) {
                profile.setSpecialisations(String.join(",", request.getSpecialisations()));
            }
        }

        profile.setUpdatedAt(java.time.LocalDateTime.now());
    }
}