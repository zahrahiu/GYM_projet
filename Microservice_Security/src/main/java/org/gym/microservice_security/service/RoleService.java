package org.gym.microservice_security.service;


import org.gym.microservice_security.entities.Role;

import java.util.List;

public interface RoleService {

    Role createRole(String roleName, String description);

    Role getRoleByName(String roleName);

    List<Role> getAllRoles();

    Role updateRole(Integer id, String name, String description);

    void deleteRole(Integer id);

    void assignPermissionToRole(String roleName, String permissionName);

    void removePermissionFromRole(String roleName, String permissionName);

    List<String> getRolePermissions(String roleName);
}