package org.gym.service_security.entity;


import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Table(name = "roles")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(unique = true, nullable = false)
    private String name; // ADMIN, CLIENT, COACH, SELLER

    @ManyToMany(mappedBy = "roles")
    private Set<UserEntity> users;
}
