package com.example.templateerp.Controllers;

import com.example.templateerp.Dtos.Requests.DemandeCongeRequest;
import com.example.templateerp.Dtos.Responses.DemandeCongeResponse;
import com.example.templateerp.dao.Entities.DemandeConge;
import com.example.templateerp.dao.Entities.EmployeeProfile;
import com.example.templateerp.dao.enums.CongeStatus;
import com.example.templateerp.Service.impl.DemandeCongeService;
import com.example.templateerp.dao.repositories.EmployeeProfileRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@PreAuthorize("hasAuthority('LEAVE_ACCESS')")
@RequestMapping("/api/conges")
public class CongesController {

    @Autowired
    private DemandeCongeService demandeCongeService;

    @Autowired
    private EmployeeProfileRepository employeeProfileRepository;

    // Création d'une demande de congé
    @PostMapping("/demander")
    public ResponseEntity<?> creerDemande(@Valid @RequestBody DemandeCongeRequest request) {
        try {
            if (request.getEmployeId() == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "L'ID de l'employé est requis."));
            }

            EmployeeProfile employe = employeeProfileRepository.findById(request.getEmployeId().intValue()).orElse(null);
            if (employe == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Employé introuvable."));
            }

            if (request.getDateFin().isBefore(request.getDateDebut())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "La date de fin doit être après la date de début."));
            }

            // --- Contrôle des jours max par an ---
            long joursDemandes = ChronoUnit.DAYS.between(request.getDateDebut(), request.getDateFin()) + 1;
            long joursRestants = demandeCongeService.calculerJoursRestants(employe.getId());

            if (joursDemandes > joursRestants) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "Vous ne pouvez pas demander plus de " + joursRestants + " jours de congé cette année."
                ));
            }

            DemandeConge demandeConge = new DemandeConge();
            demandeConge.setDateDebut(request.getDateDebut());
            demandeConge.setDateFin(request.getDateFin());
            demandeConge.setMotif(request.getMotif());
            demandeConge.setTypeConge(request.getTypeConge());
            demandeConge.setEmploye(employe);
            demandeConge.setStatut(CongeStatus.EN_ATTENTE);

            DemandeConge saved = demandeCongeService.save(demandeConge);
            DemandeCongeResponse response = demandeCongeService.traiterDemande(saved);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace(); // For debugging
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur serveur: " + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> creerDemandeCompat(@Valid @RequestBody DemandeCongeRequest request, Authentication authentication) {
        try {
            // Always get employee from authentication, ignore request.getEmployeId()
            String email = authentication.getName();
            EmployeeProfile employe = employeeProfileRepository.findByEmail(email)
                    .orElseThrow(() -> new IllegalArgumentException("Employé introuvable pour l'email: " + email));

            if (request.getDateFin().isBefore(request.getDateDebut())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "La date de fin doit être après la date de début."));
            }

            // Use employe.getId() from authentication, not request
            long joursDemandes = ChronoUnit.DAYS.between(request.getDateDebut(), request.getDateFin()) + 1;
            long joursRestants = demandeCongeService.calculerJoursRestants(employe.getId());

            if (joursDemandes > joursRestants) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "Vous ne pouvez pas demander plus de " + joursRestants + " jours de congé cette année."
                ));
            }

            DemandeConge demandeConge = new DemandeConge();
            demandeConge.setDateDebut(request.getDateDebut());
            demandeConge.setDateFin(request.getDateFin());
            demandeConge.setMotif(request.getMotif());
            demandeConge.setTypeConge(request.getTypeConge());
            demandeConge.setEmploye(employe); // Use authenticated employee
            demandeConge.setStatut(CongeStatus.EN_ATTENTE);

            DemandeConge saved = demandeCongeService.save(demandeConge);
            DemandeCongeResponse response = demandeCongeService.traiterDemande(saved);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur serveur: " + e.getMessage()));
        }
    }

    @GetMapping("/mes-demande")
    public ResponseEntity<?> getMesDemandes(Authentication authentication) {
        try {
            String email = authentication.getName();
            EmployeeProfile employe = employeeProfileRepository.findByUserEmail(email)
                    .orElseThrow(() -> new IllegalArgumentException("Employé introuvable"));

            List<DemandeConge> demandes = demandeCongeService.findByEmployeId(employe.getId());
            List<DemandeCongeResponse> responses = demandes.stream()
                    .map(demandeCongeService::traiterDemande)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la récupération des demandes: " + e.getMessage()));
        }
    }

    @PutMapping("/{demandeId}/valider")
    public ResponseEntity<?> validerDemande(@PathVariable Integer demandeId) {
        try {
            DemandeConge updated = demandeCongeService.validerDemande(demandeId);
            DemandeCongeResponse response = demandeCongeService.traiterDemande(updated);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la validation: " + e.getMessage()));
        }
    }

    // Rejeter une demande
    @PutMapping("/{demandeId}/rejeter")
    public ResponseEntity<?> rejeterDemande(@PathVariable Integer demandeId) {
        try {
            DemandeConge updated = demandeCongeService.refuserDemande(demandeId);
            DemandeCongeResponse response = demandeCongeService.traiterDemande(updated);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors du rejet: " + e.getMessage()));
        }
    }

    // Lister toutes les demandes
    @GetMapping
    public ResponseEntity<?> getAllDemandes() {
        try {
            return ResponseEntity.ok(demandeCongeService.findAll());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la récupération: " + e.getMessage()));
        }
    }

    // Solde congés pour un employé
    @GetMapping("/solde/{employeId}")
    public ResponseEntity<?> getSoldeConges(@PathVariable Integer employeId) {
        try {
            long joursRestants = demandeCongeService.calculerJoursRestants(employeId);
            long joursPris = 18 - joursRestants;
            return ResponseEntity.ok(Map.of("joursPris", joursPris, "joursRestants", joursRestants));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors du calcul du solde: " + e.getMessage()));
        }
    }

    // Lister toutes les demandes "EN ATTENTE"
    @GetMapping("/pending")
    public ResponseEntity<?> getDemandesEnAttente() {
        try {
            List<DemandeCongeResponse> responses = demandeCongeService.findByStatut(CongeStatus.EN_ATTENTE)
                    .stream()
                    .map(demandeCongeService::traiterDemande)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la récupération des demandes en attente: " + e.getMessage()));
        }
    }

    // Types de congés
    @GetMapping("/types")
    public ResponseEntity<?> getCongeTypes() {
        try {
            return ResponseEntity.ok(Arrays.asList("Annuel", "Maladie", "Exceptionnel", "Formation"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la récupération des types: " + e.getMessage()));
        }
    }

    // Add this method to your CongesController class
    @DeleteMapping("/{demandeId}")
    public ResponseEntity<?> deleteDemande(@PathVariable Integer demandeId, Authentication authentication) {
        try {
            String email = authentication.getName();
            EmployeeProfile currentUser = employeeProfileRepository.findByEmail(email)
                    .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));

            DemandeConge demande = demandeCongeService.findById(demandeId)
                    .orElseThrow(() -> new IllegalArgumentException("Demande de congé introuvable"));

            // Check if user owns the request or has HR permissions
            boolean isOwner = demande.getEmploye().getId().equals(currentUser.getId());
            boolean isHR = authentication.getAuthorities().stream()
                    .anyMatch(auth -> auth.getAuthority().contains("HR") || auth.getAuthority().contains("ADMIN"));

            if (!isOwner && !isHR) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Vous n'avez pas les permissions pour supprimer cette demande"));
            }

            // Check if status allows deletion (only pending requests can be deleted)
            if (!demande.getStatut().equals(CongeStatus.EN_ATTENTE)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Seules les demandes en attente peuvent être supprimées"));
            }

            demandeCongeService.delete(demandeId);
            return ResponseEntity.ok(Map.of("message", "Demande supprimée avec succès"));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la suppression: " + e.getMessage()));
        }
    }
}