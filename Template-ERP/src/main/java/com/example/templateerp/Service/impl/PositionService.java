package com.example.templateerp.Service.impl;

import com.example.templateerp.dao.Entities.Department;
import com.example.templateerp.dao.Entities.Position;
import com.example.templateerp.dao.repositories.EmployeeProfileRepository;
import com.example.templateerp.dao.repositories.PositionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PositionService {

    @Autowired
    private PositionRepository positionRepository;

    @Autowired
    private DepartementService departementService;
    @Autowired
    private EmployeeProfileRepository employeeProfileRepository;

    public Position createPosition(Position position) {
        if (position.getDepartment() == null || position.getDepartment().getId() == null) {
            throw new RuntimeException("Department is required for position");
        }

        if (positionRepository.findByTitreAndDepartmentId(
                position.getTitre(),
                position.getDepartment().getId()).isPresent()) {
            throw new RuntimeException("Position already exists in this department");
        }

        return positionRepository.save(position);
    }

    public Position createPositionInDepartment(String titre, Integer departmentId) {
        Department department = departementService.getDepartementById(departmentId);

        // Check if position already exists in the department
        if (positionRepository.findByTitreAndDepartmentId(titre, departmentId).isPresent()) {
            throw new RuntimeException("Position '" + titre + "' already exists in department '" + department.getNom() + "'");
        }

        Position position = new Position();
        position.setTitre(titre);
        position.setDepartment(department);

        return positionRepository.save(position);
    }


    public List<Position> getAllPositions() {
        return positionRepository.findAll();
    }

    public Position getPositionById(Integer id) {
        return positionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Position not found with id: " + id));
    }

    public Position getPositionByTitre(String titre) {
        return positionRepository.findByTitre(titre)
                .orElseThrow(() -> new RuntimeException("Position not found: " + titre));
    }

    public List<Position> getPositionsByDepartment(Integer departmentId) {
        return positionRepository.findByDepartmentId(departmentId);
    }

    public List<Position> getPositionsByDepartmentName(String departmentName) {
        Department department = departementService.getDepartmentByName(departmentName);
        return positionRepository.findByDepartmentId(department.getId());
    }


    public Position updatePosition(Integer id, Position updatedPosition) {
        Position existingPosition = getPositionById(id);

        if (!existingPosition.getTitre().equals(updatedPosition.getTitre())) {
            if (positionRepository.findByTitreAndDepartmentId(
                    updatedPosition.getTitre(),
                    existingPosition.getDepartment().getId()).isPresent()) {
                throw new RuntimeException("Position title already exists in this department");
            }
        }

        existingPosition.setTitre(updatedPosition.getTitre());

        if (updatedPosition.getDepartment() != null &&
                updatedPosition.getDepartment().getId() != null) {
            Department newDepartment = departementService.getDepartementById(
                    updatedPosition.getDepartment().getId());
            existingPosition.setDepartment(newDepartment);
        }

        return positionRepository.save(existingPosition);
    }

    public Position updatePositionTitle(Integer id, String newTitle) {
        Position position = getPositionById(id);

        if (positionRepository.findByTitreAndDepartmentId(
                newTitle,
                position.getDepartment().getId()).isPresent()) {
            throw new RuntimeException("Position title already exists in this department");
        }

        position.setTitre(newTitle);
        return positionRepository.save(position);
    }

    public void deletePosition(Integer id) {
        Position position = getPositionById(id);

        if (employeeProfileRepository.existsByPositionId(id)) {
             throw new RuntimeException("Cannot delete position as it is assigned to employees");
        }

        positionRepository.delete(position);
    }

    public void deleteAllPositionsInDepartment(Integer departmentId) {
        List<Position> positions = getPositionsByDepartment(departmentId);
        positionRepository.deleteAll(positions);
    }


    public long countPositionsInDepartment(Integer departmentId) {
        return positionRepository.countByDepartmentId(departmentId);
    }
}