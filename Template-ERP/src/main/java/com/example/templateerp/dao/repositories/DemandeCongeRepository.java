package com.example.templateerp.dao.repositories;

import com.example.templateerp.dao.Entities.DemandeConge;
import com.example.templateerp.dao.enums.CongeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DemandeCongeRepository extends JpaRepository<DemandeConge, Integer> {
    List<DemandeConge> findByEmployeId(Integer employeId);

    List<DemandeConge> findByStatut(CongeStatus statut);
}