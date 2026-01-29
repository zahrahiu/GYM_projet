package org.gym.service_security.mappers;

import org.gym.service_security.dto.UserResponseDTO;
import org.gym.service_security.entity.UserEntity;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class UserMapper {

    public UserResponseDTO toDTO(UserEntity user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setActive(user.isActive());

        dto.setRoles(
                user.getRoles()
                        .stream()
                        .map(r -> r.getName())
                        .collect(Collectors.toSet())
        );

        return dto;
    }
}
