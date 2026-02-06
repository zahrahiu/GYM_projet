package org.gym.users_service.entities;


/**
 * État du profil staff
 */
public enum ProfileStatus {
    DRAFT("Brouillon"),
    PENDING("En attente de validation"),
    VALIDATED("Validé"),
    REJECTED("Rejeté"),
    ON_WORK("En service"),
    OUT_WORK("Hors service"),
    VACATION("En congé"),
    SICK_LEAVE("En arrêt maladie");

    private final String description;

    ProfileStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}