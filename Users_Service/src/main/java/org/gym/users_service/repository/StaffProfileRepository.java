package org.gym.users_service.repository;

import org.gym.users_service.entities.StaffProfile;
import org.gym.users_service.entities.StaffRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StaffProfileRepository extends JpaRepository<StaffProfile, Integer> {

    StaffProfile findByUserId(Integer userId);

    boolean existsByUserId(Integer userId);

    List<StaffProfile> findByStaffRole(StaffRole staffRole);

    List<StaffProfile> findBySpecialite(String specialite);

    List<StaffProfile> findByDisponibleTrue();

    List<StaffProfile> findByStatus(String status);

    @Query("SELECT s FROM StaffProfile s WHERE s.salaire BETWEEN :min AND :max")
    List<StaffProfile> findBySalaireRange(@Param("min") Double min, @Param("max") Double max);

    List<StaffProfile> findBySuperviseurId(Integer superviseurId);
}