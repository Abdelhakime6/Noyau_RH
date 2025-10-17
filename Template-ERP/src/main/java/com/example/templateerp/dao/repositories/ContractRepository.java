package com.example.templateerp.dao.repositories;

import com.example.templateerp.dao.Entities.Contract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ContractRepository extends JpaRepository<Contract, Integer> {

    @Query("SELECT c FROM Contract c WHERE c.employee.id = :employeeId ORDER BY c.DateDebut DESC")
    Optional<Contract> findByEmployeeId(@Param("employeeId") Integer employeeId);

    @Query("SELECT c FROM Contract c WHERE c.employee.id = :employeeId AND c.DateFin IS NULL")
    Optional<Contract> findActiveContractByEmployeeId(@Param("employeeId") Integer employeeId);
}