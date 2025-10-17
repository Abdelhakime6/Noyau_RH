package com.example.templateerp.Controllers;


import com.example.templateerp.Service.impl.PositionService;
import com.example.templateerp.dao.Entities.Position;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/position")
public class PositionController {

    @Autowired
    private PositionService positionService;

    @GetMapping("/all")
    public ResponseEntity<List<Position>> getAllPositions() {
        try {
            List<Position> positions = positionService.getAllPositions();
            return ResponseEntity.ok(positions);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/create")
    public ResponseEntity<Position> createPosition(@RequestBody Position position) {
        try {
            Position createdPosition = positionService.createPosition(position);
            return ResponseEntity.ok(createdPosition);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/create-in-department")
    public ResponseEntity<Position> createPositionInDepartment(
            @RequestParam String titre,
            @RequestParam Integer departmentId) {
        try {
            Position createdPosition = positionService.createPositionInDepartment(titre, departmentId);
            return ResponseEntity.ok(createdPosition);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Position> updatePosition(@PathVariable Integer id, @RequestBody Position position) {
        try {
            Position updatedPosition = positionService.updatePosition(id, position);
            return ResponseEntity.ok(updatedPosition);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/update-title/{id}")
    public ResponseEntity<Position> updatePositionTitle(@PathVariable Integer id, @RequestParam String newTitle) {
        try {
            Position updatedPosition = positionService.updatePositionTitle(id, newTitle);
            return ResponseEntity.ok(updatedPosition);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deletePosition(@PathVariable Integer id) {
        try {
            positionService.deletePosition(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Position> getPositionById(@PathVariable Integer id) {
        try {
            Position position = positionService.getPositionById(id);
            return ResponseEntity.ok(position);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/titre/{titre}")
    public ResponseEntity<Position> getPositionByTitre(@PathVariable String titre) {
        try {
            Position position = positionService.getPositionByTitre(titre);
            return ResponseEntity.ok(position);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<Position>> getPositionsByDepartment(@PathVariable Integer departmentId) {
        try {
            List<Position> positions = positionService.getPositionsByDepartment(departmentId);
            return ResponseEntity.ok(positions);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/department/name/{departmentName}")
    public ResponseEntity<List<Position>> getPositionsByDepartmentName(@PathVariable String departmentName) {
        try {
            List<Position> positions = positionService.getPositionsByDepartmentName(departmentName);
            return ResponseEntity.ok(positions);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @DeleteMapping("/department/{departmentId}")
    public ResponseEntity<Void> deleteAllPositionsInDepartment(@PathVariable Integer departmentId) {
        try {
            positionService.deleteAllPositionsInDepartment(departmentId);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/count/department/{departmentId}")
    public ResponseEntity<Long> countPositionsInDepartment(@PathVariable Integer departmentId) {
        try {
            long count = positionService.countPositionsInDepartment(departmentId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}