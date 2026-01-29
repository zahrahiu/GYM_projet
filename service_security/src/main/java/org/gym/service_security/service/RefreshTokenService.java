package org.gym.service_security.service;

import org.gym.service_security.entity.RefreshToken;
import org.gym.service_security.entity.UserEntity;

public interface RefreshTokenService {

    // Créer un refresh token pour un utilisateur
    RefreshToken createRefreshToken(Integer userId);

    // Vérifier si un refresh token est valide
    RefreshToken verifyRefreshToken(String token);

    // Révoquer un refresh token
    void revokeRefreshToken(String token);

    // Révoquer tous les refresh tokens d’un utilisateur
    void revokeAllUserTokens(Integer userId);
}
