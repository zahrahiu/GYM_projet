package org.gym.microservice_security.repository;


import org.gym.microservice_security.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByMembershipNumber(String membershipNumber);

    List<User> findByActiveTrue();

    List<User> findByRoles_Name(String roleName);

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name IN :roleNames")
    List<User> findByRolesNames(@Param("roleNames") List<String> roleNames);

    @Query("SELECT u FROM User u WHERE u.subscriptionEndDate < CURRENT_TIMESTAMP AND u.active = true")
    List<User> findUsersWithExpiredSubscription();
}