package com.example.templateerp.Service.impl;

import com.example.templateerp.dao.Entities.Department;
import com.example.templateerp.dao.repositories.DepartementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartementService {
    @Autowired
    private DepartementRepository departementRepository;
    @Autowired
    private LogService logService;

    public List<Department> getAllDepartment(){
        return departementRepository.findAll();
    }

    public Department createDepartement(Department department){
        if(departementRepository.findBynom(department.getNom()).isPresent()){
            throw new RuntimeException("Departement deja existe");
        }
        logService.log("DEPARTMENT_CREATED",
                "Department: " + department.getNom() + ", ID: " + department.getId());
        return departementRepository.save(department);
    }

    public Department updateDepartement(Integer id, Department department){
        Department dep = departementRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Depatement n'existe pas")
        );
        dep.setNom(department.getNom());

        logService.log("DEPARTMENT_UPDATED",
                "Department ID: " + id + ", New name: " + department.getNom());
        return departementRepository.save(dep);
    }

    public void deleteDepatement(Integer id){
        departementRepository.deleteById(id);
        logService.log("DEPARTMENT_DELETED", "Department ID: " + id);
    }

    public Department getDepartementById(Integer id){
        return departementRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Depatement n'existe pas")
        );
    }

    public Department getDepartmentByName(String nom) {
        return departementRepository.findBynom(nom).orElseThrow(
                () -> new RuntimeException("Depatement n'existe pas"));
    }



}
