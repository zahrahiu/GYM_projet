package org.gym.service_security.controller;

import lombok.RequiredArgsConstructor;
import org.gym.service_security.dto.UserRequestDTO;
import org.gym.service_security.dto.UserResponseDTO;
import org.gym.service_security.entity.RefreshToken;
import org.gym.service_security.service.AuthService;
import org.gym.service_security.service.RefreshTokenService;
import org.gym.service_security.config.JwtService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;

    // ====== REGISTER ======
    @PostMapping("/register")
    public UserResponseDTO register(@RequestBody UserRequestDTO request) {
        return authService.register(request);
    }

    // ====== LOGIN ======
    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> body) {
        return authService.login(body.get("email"), body.get("password"));
    }

    // ====== REFRESH TOKEN ======
    @PostMapping("/refresh")
    public Map<String, String> refresh(@RequestBody Map<String, String> body) {
        String refreshTokenStr = body.get("refreshToken");

        // 1️⃣ Verify refresh token
        RefreshToken refreshToken = refreshTokenService.verifyRefreshToken(refreshTokenStr);

        // 2️⃣ Generate new access token
        String email = refreshToken.getUser().getEmail();
        var roles = refreshToken.getUser().getRoles();
        String newAccessToken = jwtService.generateToken(email, Map.of(
                "roles", roles.stream().map(r -> r.getName()).toList()
        ));

        return Map.of(
                "accessToken", newAccessToken,
                "refreshToken", refreshTokenStr // on garde le même refresh token
        );
    }

    // ====== LOGOUT ======
    @PostMapping("/logout")
    public String logout(@RequestBody Map<String, String> body) {
        String refreshTokenStr = body.get("refreshToken");
        refreshTokenService.revokeRefreshToken(refreshTokenStr);
        return "Logged out successfully";
    }
}
