package org.gym.service_security.dto;

import lombok.*;

import java.util.Set;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDTO {

    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private Integer tokenExpiresIn; // en secondes

    private Integer id;
    private String email;
    private boolean active;
    private Set<String> roles;
}
