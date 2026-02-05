package org.gym.microservice_security.mapper;

import org.gym.microservice_security.dto.UserRequestDTO;
import org.gym.microservice_security.dto.UserResponseDTO;
import org.gym.microservice_security.entities.Role;
import org.gym.microservice_security.entities.User;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class UserMapper {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public User toEntity(UserRequestDTO dto) {
        User user = new User();
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setGender(dto.getGender());
        user.setMembershipNumber(dto.getMembershipNumber());
        user.setSubscriptionType(dto.getSubscriptionType());

        if (dto.getDateOfBirth() != null) {
            user.setDateOfBirth(LocalDateTime.parse(dto.getDateOfBirth() + "T00:00:00"));
        }

        if (dto.getSubscriptionEndDate() != null) {
            user.setSubscriptionEndDate(LocalDateTime.parse(dto.getSubscriptionEndDate() + "T23:59:59"));
        }

        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        return user;
    }

    public UserResponseDTO toDto(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setGender(user.getGender());
        dto.setMembershipNumber(user.getMembershipNumber());
        dto.setSubscriptionType(user.getSubscriptionType());
        dto.setSubscriptionEndDate(user.getSubscriptionEndDate());
        dto.setActive(user.isActive());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());

        // Rôles
        if (user.getRoles() != null) {
            Set<String> roleNames = user.getRoles().stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet());
            dto.setRoles(roleNames);

            // Permissions
            Set<String> permissions = new HashSet<>();
            user.getRoles().forEach(role -> {
                if (role.getPermissions() != null) {
                    role.getPermissions().forEach(perm ->
                            permissions.add(perm.getName())
                    );
                }
            });
            dto.setPermissions(permissions);
        }

        return dto;
    }

    public User updateEntityFromDto(User user, UserRequestDTO dto) {
        if (dto.getFirstName() != null) {
            user.setFirstName(dto.getFirstName());
        }
        if (dto.getLastName() != null) {
            user.setLastName(dto.getLastName());
        }
        if (dto.getPhone() != null) {
            user.setPhone(dto.getPhone());
        }
        if (dto.getGender() != null) {
            user.setGender(dto.getGender());
        }
        if (dto.getMembershipNumber() != null) {
            user.setMembershipNumber(dto.getMembershipNumber());
        }
        if (dto.getSubscriptionType() != null) {
            user.setSubscriptionType(dto.getSubscriptionType());
        }

        user.setUpdatedAt(LocalDateTime.now());

        return user;
    }
}