package com.example.templateerp.Controllers;

import com.example.templateerp.dao.Entities.Contract;
import com.example.templateerp.Dtos.Requests.ContractRequest;
import com.example.templateerp.Service.impl.ContractService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.List;

@RestController
@PreAuthorize("hasAuthority('CONTRACTS_ACCESS')")
@RequestMapping("api/contracts")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ContractController {

    private final ContractService contractService;


    @PostMapping("/create")
    public ResponseEntity<Contract> createContract(@RequestBody ContractRequest request) throws Exception {
        return ResponseEntity.ok(contractService.createContract(request));
    }

    // Get all contracts for HR view
    @GetMapping("/all")
    public ResponseEntity<List<Contract>> getAllContracts() {
        try {
            List<Contract> contracts = contractService.getAllContracts();
            return ResponseEntity.ok(contracts);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // Get contract by employee ID
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<Contract> getContractByEmployeeId(@PathVariable Integer employeeId) {
        Contract contract = contractService.getContractByEmployeeId(employeeId);
        if (contract == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(contract);
    }

    // FIXED: Changed to use /contract/{contractId} to avoid conflicts
    @GetMapping("/contract/{contractId}")
    public ResponseEntity<Contract> getContractById(@PathVariable Integer contractId) {
        try {
            Contract contract = contractService.getContractById(contractId);
            if (contract == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(contract);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // Update contract
    @PutMapping("/{contractId}")
    public ResponseEntity<Contract> updateContract(
            @PathVariable Integer contractId,
            @RequestBody ContractRequest request) {
        try {
            Contract updated = contractService.updateContract(contractId, request);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // Delete contract
    @DeleteMapping("/{contractId}")
    public ResponseEntity<Void> deleteContract(@PathVariable Integer contractId) {
        try {
            contractService.deleteContract(contractId);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{contractId}/download")
    public ResponseEntity<InputStreamResource> downloadContract(@PathVariable Integer contractId) {
        try {
            Contract contract = contractService.getContractById(contractId);
            if (contract == null || contract.getPdfFilePath() == null) {
                return ResponseEntity.notFound().build();
            }

            FileInputStream fileInputStream = new FileInputStream(contract.getPdfFilePath());
            InputStreamResource resource = new InputStreamResource(fileInputStream);

            String filename = "contract_" + contract.getEmployee().getId() + ".pdf";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(resource);

        } catch (FileNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{contractId}/view")
    public ResponseEntity<InputStreamResource> viewContract(@PathVariable Integer contractId) {
        try {
            Contract contract = contractService.getContractById(contractId);
            if (contract == null || contract.getPdfFilePath() == null) {
                return ResponseEntity.notFound().build();
            }

            FileInputStream fileInputStream = new FileInputStream(contract.getPdfFilePath());
            InputStreamResource resource = new InputStreamResource(fileInputStream);

            String filename = "contract_" + contract.getEmployee().getId() + ".pdf";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(resource);

        } catch (FileNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}