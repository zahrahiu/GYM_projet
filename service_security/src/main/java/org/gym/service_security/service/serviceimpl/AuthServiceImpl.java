package org.gym.service_security.service.serviceimpl;


import lombok.RequiredArgsConstructor;
import org.gym.service_security.config.JwtService;
import org.gym.service_security.dto.UserRequestDTO;
import org.gym.service_security.dto.UserResponseDTO;
import org.gym.service_security.entity.RoleEntity;
import org.gym.service_security.entity.UserEntity;
import org.gym.service_security.mappers.UserMapper;
import org.gym.service_security.repository.RoleRepository;
import org.gym.service_security.repository.UserRepository;
import org.gym.service_security.service.AuthService;
import org.gym.service_security.service.RefreshTokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    // ================= REGISTER =================
    @Override
    public UserResponseDTO register(UserRequestDTO request) {

        // 1️⃣ check email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // 2️⃣ create user
        UserEntity user = new UserEntity();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // 3️⃣ roles
        Set<RoleEntity> roles = new HashSet<>();

        if (request.getRoles() == null || request.getRoles().isEmpty()) {
            RoleEntity clientRole = roleRepository
                    .findByName("CLIENT")
                    .orElseThrow(() -> new RuntimeException("Role CLIENT not found"));
            roles.add(clientRole);
        } else {
            request.getRoles().forEach(r -> {
                if (r.equalsIgnoreCase("ADMIN")) {
                    throw new RuntimeException("Cannot assign ADMIN role");
                }

                RoleEntity role = roleRepository
                        .findByName(r.toUpperCase())
                        .orElseThrow(() -> new RuntimeException("Role not found"));

                roles.add(role);
            });
        }

        user.setRoles(roles);

        // 4️⃣ save
        UserEntity savedUser = userRepository.save(user);

        // 5️⃣ return DTO
        return userMapper.toDTO(savedUser);
    }



    // ================= LOGIN =================
    @Override
    public Map<String, String> login(String email, String password) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        // Roles en claims
        Set<String> roles = new HashSet<>();
        user.getRoles().forEach(r -> roles.add(r.getName()));

        String accessToken = jwtService.generateToken(email, Map.of("roles", roles));
        String refreshToken = refreshTokenService.createRefreshToken(user.getId()).getToken();

        return Map.of(
                "accessToken", accessToken,
                "refreshToken", refreshToken
        );
    }



}
