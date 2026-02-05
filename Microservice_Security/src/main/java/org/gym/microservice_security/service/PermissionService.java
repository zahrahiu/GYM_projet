package org.gym.microservice_security.service;


import org.gym.microservice_security.entities.PermissionEntity;

import java.util.List;

public interface PermissionService {

    PermissionEntity createPermission(String name, String description);

    List<PermissionEntity> getAllPermissions();

    PermissionEntity getPermissionByName(String name);

    PermissionEntity updatePermission(Integer id, String name, String description);

    void deletePermission(Integer id);

    void initGymPermissions();
}