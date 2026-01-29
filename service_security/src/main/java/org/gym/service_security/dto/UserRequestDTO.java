package org.gym.service_security.dto;


import lombok.*;

import java.util.Set;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserRequestDTO {

    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private Set<String> roles; // ADMIN / CLIENT / COACH / SELLER
}
