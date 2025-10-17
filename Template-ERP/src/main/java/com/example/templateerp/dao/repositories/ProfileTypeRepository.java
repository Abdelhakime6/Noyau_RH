package com.example.templateerp.dao.repositories;

import com.example.templateerp.dao.Entities.ProfileType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfileTypeRepository extends JpaRepository<ProfileType, Integer> {
    boolean existsByType(String type);
    ProfileType findByType(String type);
}