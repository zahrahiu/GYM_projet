package org.gym.microservice_security.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDTO {

    private Integer id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String gender;
    private String membershipNumber;
    private String subscriptionType;
    private LocalDateTime subscriptionEndDate;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Set<String> roles;
    private Set<String> permissions;

    // Token fields (only for login/refresh responses)
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private Integer tokenExpiresIn;
}