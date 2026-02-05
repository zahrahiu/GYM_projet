package org.gym.microservice_security.service;


import org.gym.microservice_security.dto.UserRequestDTO;
import org.gym.microservice_security.dto.UserResponseDTO;

import java.util.List;

public interface UserService {

    UserResponseDTO registerUser(UserRequestDTO request);

    UserResponseDTO createUser(UserRequestDTO request);

    UserResponseDTO getUserById(Integer id);

    UserResponseDTO getUserByEmail(String email);

    List<UserResponseDTO> getAllUsers();

    List<UserResponseDTO> getUsersByRole(String roleName);

    List<UserResponseDTO> getActiveUsers();

    UserResponseDTO updateUser(Integer id, UserRequestDTO request);

    UserResponseDTO updateUserStatus(Integer id, Boolean active);

    UserResponseDTO assignRoleToUser(Integer userId, String roleName);

    UserResponseDTO removeRoleFromUser(Integer userId, String roleName);

    void deleteUser(Integer id);

    boolean existsByEmail(String email);

    boolean existsByMembershipNumber(String membershipNumber);
}