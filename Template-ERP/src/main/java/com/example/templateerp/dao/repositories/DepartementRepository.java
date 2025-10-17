package com.example.templateerp.dao.repositories;

import com.example.templateerp.dao.Entities.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DepartementRepository extends JpaRepository<Department, Integer> {
    Optional<Department> findBynom(String nom);

}
