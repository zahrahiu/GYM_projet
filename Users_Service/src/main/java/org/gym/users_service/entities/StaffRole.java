package org.gym.users_service.entities;


/**
 * Rôles du staff du GYM
 */
public enum StaffRole {
    COACH("Coach sportif"),
    VENDEUR("Vendeur de produits"),
    RECEPTIONNISTE("Réceptionniste"),
    MAINTENANCE("Technicien maintenance"),
    MANAGER("Manager du GYM"),
    ADMIN("Administrateur GYM"),
    DEFAULT("Non défini");

    private final String description;

    StaffRole(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
