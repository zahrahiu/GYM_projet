package org.gym.microservice_security.repository;


import org.gym.microservice_security.entities.PermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PermissionEntityRepository extends JpaRepository<PermissionEntity, Integer> {

    Optional<PermissionEntity> findByName(String name);

    boolean existsByName(String name);
}