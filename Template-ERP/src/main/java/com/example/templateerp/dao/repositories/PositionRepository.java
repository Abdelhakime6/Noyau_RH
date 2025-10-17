package com.example.templateerp.dao.repositories;

import com.example.templateerp.dao.Entities.Position;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PositionRepository extends JpaRepository<Position, Integer> {

    Optional<Position> findByTitre(String titre);

    @Query("SELECT p FROM Position p WHERE p.titre = :titre AND p.department.id = :departmentId")
    Optional<Position> findByTitreAndDepartmentId(@Param("titre") String titre, @Param("departmentId") Integer departmentId);

    List<Position> findByDepartmentId(Integer departmentId);

    @Query("SELECT p FROM Position p WHERE p.department.nom = :departmentName")
    List<Position> findByDepartmentNom(@Param("departmentName") String departmentName);

    long countByDepartmentId(Integer departmentId);

    boolean existsByDepartmentId(Integer departmentId);

    @Query("SELECT p FROM Position p WHERE LOWER(p.titre) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Position> findByTitreContainingIgnoreCase(@Param("keyword") String keyword);

    void deleteByDepartmentId(Integer departmentId);
}