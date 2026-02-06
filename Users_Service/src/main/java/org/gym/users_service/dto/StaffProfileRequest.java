package org.gym.users_service.dto;

import jakarta.validation.constraints.*;
import org.gym.users_service.entities.StaffRole;
import org.hibernate.annotations.processing.Pattern;

import java.time.LocalDate;

public class StaffProfileRequest {

    private String telephone;

    @Email(message = "Email invalide")
    private String email;

    private String adresse;

    @Past(message = "La date de naissance doit être dans le passé")
    private LocalDate dateNaissance;

    private String cin;

    @NotNull(message = "Le rôle staff est obligatoire")
    private StaffRole staffRole;

    @NotBlank(message = "La spécialité/département est obligatoire")
    private String specialite;

    @PastOrPresent(message = "La date d'embauche ne peut pas être dans le futur")
    private LocalDate dateEmbauche;

    private Integer superviseurId;

    // Champs spécifiques au GYM
    private Double salaire;
    private String certification;
    private String niveauExperience; // DEBUTANT, INTERMEDIAIRE, EXPERT
    private Integer heuresTravailSemaine;
    private String[] specialisations; // Bodybuilding, Cardio, Yoga, etc.

    public StaffProfileRequest() {}

    // Getters & Setters
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public LocalDate getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(LocalDate dateNaissance) { this.dateNaissance = dateNaissance; }

    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }

    public StaffRole getStaffRole() { return staffRole; }
    public void setStaffRole(StaffRole staffRole) { this.staffRole = staffRole; }

    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }

    public LocalDate getDateEmbauche() { return dateEmbauche; }
    public void setDateEmbauche(LocalDate dateEmbauche) { this.dateEmbauche = dateEmbauche; }

    public Integer getSuperviseurId() { return superviseurId; }
    public void setSuperviseurId(Integer superviseurId) { this.superviseurId = superviseurId; }

    public Double getSalaire() { return salaire; }
    public void setSalaire(Double salaire) { this.salaire = salaire; }

    public String getCertification() { return certification; }
    public void setCertification(String certification) { this.certification = certification; }

    public String getNiveauExperience() { return niveauExperience; }
    public void setNiveauExperience(String niveauExperience) { this.niveauExperience = niveauExperience; }

    public Integer getHeuresTravailSemaine() { return heuresTravailSemaine; }
    public void setHeuresTravailSemaine(Integer heuresTravailSemaine) { this.heuresTravailSemaine = heuresTravailSemaine; }

    public String[] getSpecialisations() { return specialisations; }
    public void setSpecialisations(String[] specialisations) { this.specialisations = specialisations; }
}