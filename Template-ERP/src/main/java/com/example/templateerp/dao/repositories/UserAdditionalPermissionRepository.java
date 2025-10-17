package com.example.templateerp.dao.repositories;

import com.example.templateerp.dao.Entities.UserAdditionalPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserAdditionalPermissionRepository extends JpaRepository<UserAdditionalPermission, Integer> {
    List<UserAdditionalPermission> findByUserId(Integer userId);
    void deleteByUserIdAndPermissionId(Integer userId, Integer permissionId);
    boolean existsByUserIdAndPermissionId(Integer userId, Integer permissionId);

    void deleteByUserId(Integer userId);
}