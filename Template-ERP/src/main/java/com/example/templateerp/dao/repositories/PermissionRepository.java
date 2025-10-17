package com.example.templateerp.dao.repositories;

import com.example.templateerp.dao.Entities.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Integer> {
    boolean existsByAction(String action);
    Permission findByAction(String action);
}