package org.gym.service_security.service;

import org.gym.service_security.dto.UserRequestDTO;
import org.gym.service_security.dto.UserResponseDTO;

import java.util.Map;

public interface AuthService {

    // Register user
    UserResponseDTO register(UserRequestDTO request);

    // Login user => retourne accessToken + refreshToken
    Map<String, String> login(String email, String password);

    // Refresh token => retourne nouveau accessToken

    // Logout user (révoquer le refresh token)
}
