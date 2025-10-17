package com.example.templateerp.Service.impl;

import com.example.templateerp.dao.Entities.Contract;
import com.example.templateerp.dao.Entities.EmployeeProfile;
import com.example.templateerp.dao.enums.ContractType;
import com.example.templateerp.dao.repositories.ContractRepository;
import com.example.templateerp.dao.repositories.EmployeeProfileRepository;
import com.example.templateerp.Dtos.Requests.ContractRequest;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContractService {

    private final ContractRepository contractRepository;
    private final EmployeeProfileRepository employeeProfileRepository;
    private final LogService logService;

    public Contract createContract(ContractRequest request) throws Exception {
        EmployeeProfile employee = employeeProfileRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Contract contract = Contract.builder()
                .employee(employee)
                .NomEntreprise(request.getNomEntreprise())
                .AddresseEntreprise(request.getAddresseEntreprise())
                .contractType(request.getContractType())
                .DateDebut(request.getDateDebut())
                .DateFin(request.getDateFin())
                .salaire(request.getSalaire())
                .PeriodeEssaiMois(request.getPeriodeEssaiMois())
                .Conge_annuel(request.getCongeAnnuel())
                .Clauses_speciales(request.getClausesSpeciales())
                .Location(request.getLocation())
                .build();

        contract = contractRepository.save(contract);


        String filePath = generateContractPDF(contract);
        contract.setPdfFilePath(filePath);
        logService.log("CONTRACT_CREATED",
                "Contract ID: " + contract.getId() + ", Employee: " + contract.getEmployee().getId() +
                        ", Type: " + contract.getContractType() + ", Company: " + contract.getNomEntreprise());
        return contractRepository.save(contract);
    }

    public Contract getContractById(Integer contractId) {
        return contractRepository.findById(contractId).orElse(null);
    }

    public Contract getContractByEmployeeId(Integer employeeId) {
        return contractRepository.findByEmployeeId(employeeId).orElse(null);
    }

    public List<Contract> getAllContracts() {
        return contractRepository.findAll();
    }

    public Contract updateContract(Integer contractId, ContractRequest request) throws Exception {
        Contract existingContract = contractRepository.findById(contractId)
                .orElseThrow(() -> new RuntimeException("Contract not found"));

        EmployeeProfile employee = employeeProfileRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        existingContract.setEmployee(employee);
        existingContract.setNomEntreprise(request.getNomEntreprise());
        existingContract.setAddresseEntreprise(request.getAddresseEntreprise());
        existingContract.setContractType(request.getContractType());
        existingContract.setDateDebut(request.getDateDebut());
        existingContract.setDateFin(request.getDateFin());
        existingContract.setSalaire(request.getSalaire());
        existingContract.setPeriodeEssaiMois(request.getPeriodeEssaiMois());
        existingContract.setConge_annuel(request.getCongeAnnuel());
        existingContract.setClauses_speciales(request.getClausesSpeciales());
        existingContract.setLocation(request.getLocation());

        String filePath = generateContractPDF(existingContract);
        existingContract.setPdfFilePath(filePath);
        logService.log("CONTRACT_UPDATED",
                "Contract ID: " + contractId + ", Employee: " + existingContract.getEmployee().getId() +
                        ", Type: " + existingContract.getContractType());
        return contractRepository.save(existingContract);
    }

    public void deleteContract(Integer contractId) {
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new RuntimeException("Contract not found"));


        if (contract.getPdfFilePath() != null) {
            File pdfFile = new File(contract.getPdfFilePath());
            if (pdfFile.exists()) {
                pdfFile.delete();
            }
        }
        logService.log("CONTRACT_DELETED",
                "Contract ID: " + contractId + ", Employee: " + contract.getEmployee().getId() +
                        ", Type: " + contract.getContractType());
        contractRepository.delete(contract);
    }

        private String generateContractPDF(Contract contract) throws Exception {
            // Create directory if needed
            File contractsDir = new File("contracts");
            if (!contractsDir.exists()) {
                contractsDir.mkdirs();
            }

            String fileName = "contract_" + contract.getEmployee().getId() + "_" + contract.getId() + ".pdf";
            String filePath = "contracts/" + fileName;

            Document document = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();

            // Fonts
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BaseColor.DARK_GRAY);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 11);
            Font smallFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            // Company header
            Paragraph companyHeader = new Paragraph(contract.getNomEntreprise(), titleFont);
            companyHeader.setAlignment(Element.ALIGN_RIGHT);
            document.add(companyHeader);

            Paragraph companyAddress = new Paragraph(contract.getAddresseEntreprise(), smallFont);
            companyAddress.setAlignment(Element.ALIGN_RIGHT);
            document.add(companyAddress);
            document.add(Chunk.NEWLINE);

            // Date and location
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            Paragraph datePara = new Paragraph("Fait à " + contract.getLocation() + ", le " +
                    contract.getDateDebut().format(formatter), smallFont);
            document.add(datePara);
            document.add(Chunk.NEWLINE);

            // Employee information
            document.add(new Paragraph("À l'attention de:", headerFont));
            document.add(new Paragraph("Madame/Monsieur " +
                    contract.getEmployee().getNom() + " " + contract.getEmployee().getPrenom(), normalFont));
            document.add(new Paragraph("Adresse: " +
                    (contract.getEmployee().getAddress() != null ? contract.getEmployee().getAddress() : "Non spécifiée"), normalFont));
            document.add(new Paragraph("CIN: " +
                    (contract.getEmployee().getNationalId() != null ? contract.getEmployee().getNationalId() : "Non spécifiée"), normalFont));
            document.add(Chunk.NEWLINE);

            // Object
            String contractTitle = contract.getContractType() == ContractType.STAGE ?
                    "CONVENTION DE STAGE" : "CONTRAT DE TRAVAIL";
            Paragraph title = new Paragraph(contractTitle, titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // Introduction
            String introText = contract.getContractType() == ContractType.STAGE ?
                    "Conformément à notre accord, vous trouverez ci-après les conditions de votre stage au sein de notre entreprise " +
                            contract.getNomEntreprise() + " à compter du " + contract.getDateDebut().format(formatter) + "." :
                    "Vous trouverez ci-après les conditions de travail selon votre engagement avec notre entreprise " +
                            contract.getNomEntreprise() + " à compter du " + contract.getDateDebut().format(formatter) + ".";
            document.add(new Paragraph(introText, normalFont));
            document.add(Chunk.NEWLINE);

            // Article counter
            int articleNum = 1;
            document.add(new Paragraph("Article " + articleNum++ + " - " +
                    (contract.getContractType() == ContractType.STAGE ? "Objet du stage" : "Fonction"), headerFont));
            String position = "À déterminer";
            try {
                if (contract.getEmployee().getPosition() != null && contract.getEmployee().getPosition().getTitre() != null) {
                    position = contract.getEmployee().getPosition().getTitre();
                }
            } catch (Exception e) {
                position = "À déterminer";
            }

            String positionText = contract.getContractType() == ContractType.STAGE ?
                    "Madame/Monsieur " + contract.getEmployee().getNom() + " " + contract.getEmployee().getPrenom() +
                            " effectuera un stage ayant pour objet: " + position + "." :
                    "Madame/Monsieur " + contract.getEmployee().getNom() + " " + contract.getEmployee().getPrenom() +
                            " exercera la fonction de " + position + " au sein de l'entreprise.";
            document.add(new Paragraph(positionText, normalFont));
            document.add(Chunk.NEWLINE);

            document.add(new Paragraph("Article " + articleNum++ + " - Durée", headerFont));
            String durationText;
            if (contract.getContractType() == ContractType.CDI) {
                durationText = "Le présent contrat est un Contrat à Durée Indéterminée (CDI) et prend effet à compter du " +
                        contract.getDateDebut().format(formatter) + ".";
            } else if (contract.getContractType() == ContractType.CDD) {
                if (contract.getDateFin() == null) {
                    throw new IllegalArgumentException("End date is required for CDD contracts");
                }
                durationText = "Le présent contrat est un Contrat à Durée Déterminée (CDD) pour une période de " +
                        calculateDuration(contract.getDateDebut(), contract.getDateFin()) +
                        " à compter du " + contract.getDateDebut().format(formatter) +
                        " jusqu'au " + contract.getDateFin().format(formatter) + ".";
            } else if (contract.getContractType() == ContractType.STAGE) {
                if (contract.getDateFin() == null) {
                    throw new IllegalArgumentException("End date is required for internship contracts");
                }
                durationText = "Le stage a une durée de " + calculateDuration(contract.getDateDebut(), contract.getDateFin()) +
                        " à compter du " + contract.getDateDebut().format(formatter) +
                        " jusqu'au " + contract.getDateFin().format(formatter) + ".";
            } else {
                durationText = "Le présent contrat prend effet à compter du " +
                        contract.getDateDebut().format(formatter) + ".";
            }
            document.add(new Paragraph(durationText, normalFont));
            document.add(Chunk.NEWLINE);
            // Article 4 - Compensation
            document.add(new Paragraph("Article " + articleNum++ + " - " +
                    (contract.getContractType() == ContractType.STAGE ? "Gratification" : "Rémunération"),
                    headerFont));
            if (contract.getContractType() == ContractType.STAGE) {
                if (contract.getSalaire().compareTo(BigDecimal.ZERO) > 0) {
                    document.add(new Paragraph(
                            "En contrepartie de votre stage, vous percevrez une gratification mensuelle de " +
                                    contract.getSalaire() + " MAD.",
                            normalFont));
                } else {
                    document.add(new Paragraph(
                            "Le présent stage n'est pas rémunéré.",
                            normalFont));
                }
            } else {
                document.add(new Paragraph(
                        "En contrepartie de vos services, vous percevrez une rémunération mensuelle brute de " +
                                contract.getSalaire() + " MAD.",
                        normalFont));
                document.add(new Paragraph(
                        "Le paiement sera effectué par virement bancaire le dernier jour ouvrable de chaque mois.",
                        normalFont));
            }
            document.add(Chunk.NEWLINE);

            // Article 5 - Vacation (not for internships)
            if (contract.getContractType() != ContractType.STAGE) {
                document.add(new Paragraph("Article " + articleNum++ + " - Congés", headerFont));
                document.add(new Paragraph(
                        "Vous bénéficierez de " + contract.getConge_annuel() + " jours de congés payés par année " +
                                "de travail, conformément à la législation en vigueur.",
                        normalFont));
                document.add(Chunk.NEWLINE);
            }
            if (contract.getClauses_speciales() != null && !contract.getClauses_speciales().trim().isEmpty()) {
                String[] customArticles = contract.getClauses_speciales().split("\n");
                for (String article : customArticles) {
                    if (!article.trim().isEmpty()) {
                        int colonIndex = article.indexOf(':');
                        String articleTitle = (colonIndex > 0) ? article.substring(0, colonIndex).trim() : article.trim();
                        String articleContent = (colonIndex > 0) ? article.substring(colonIndex + 1).trim() : "";

                        document.add(new Paragraph("Article " + articleNum++ + " - " + articleTitle, headerFont));
                        if (!articleContent.isEmpty()) {
                            document.add(new Paragraph(articleContent, normalFont));
                        }
                        document.add(Chunk.NEWLINE);
                    }
                }
            }

            document.add(new Paragraph("Article " + articleNum++ + " - Dispositions générales", headerFont));
            String generalTerms = contract.getContractType() == ContractType.STAGE ?
                    "La présente convention est régie par les dispositions légales relatives aux stages.\n" +
                            "Le stagiaire est tenu de respecter le règlement intérieur de l'entreprise.\n" +
                            "Toute modification à la présente convention devra faire l'objet d'un avenant écrit et signé par les deux parties." :
                    "Le présent contrat est régi par le Code du travail marocain.\n" +
                            "L'employé est tenu de respecter le règlement intérieur de l'entreprise.\n" +
                            "Toute modification au présent contrat devra faire l'objet d'un avenant écrit et signé par les deux parties.\n" +
                            "En cas de litige, les tribunaux compétents seront ceux du siège social de l'entreprise.";
            document.add(new Paragraph(generalTerms, normalFont));
            document.add(Chunk.NEWLINE);

            document.add(new Paragraph("Fait en deux exemplaires originaux, un pour chaque partie.", normalFont));
            document.add(Chunk.NEWLINE);

            PdfPTable signatureTable = new PdfPTable(2);
            signatureTable.setWidthPercentage(100);
            signatureTable.setSpacingBefore(20);

            PdfPCell employeeCell = new PdfPCell();
            employeeCell.setBorder(Rectangle.NO_BORDER);
            employeeCell.addElement(new Paragraph(
                    contract.getContractType() == ContractType.STAGE ? "Pour le stagiaire:" : "Pour l'employé:",
                    normalFont));
            employeeCell.addElement(new Paragraph(" ", normalFont));
            employeeCell.addElement(new Paragraph("_________________________", normalFont));
            employeeCell.addElement(new Paragraph(
                    contract.getEmployee().getNom() + " " + contract.getEmployee().getPrenom(), normalFont));
            employeeCell.addElement(new Paragraph("Date: _____________", normalFont));

            PdfPCell employerCell = new PdfPCell();
            employerCell.setBorder(Rectangle.NO_BORDER);
            employerCell.addElement(new Paragraph("Pour l'employeur:", normalFont));
            employerCell.addElement(new Paragraph(" ", normalFont));
            employerCell.addElement(new Paragraph("_________________________", normalFont));
            employerCell.addElement(new Paragraph("Le Représentant Légal", normalFont));
            employerCell.addElement(new Paragraph("Date: _____________", normalFont));

            signatureTable.addCell(employeeCell);
            signatureTable.addCell(employerCell);
            document.add(signatureTable);

            document.close();
            return filePath;
        }

        private String calculateDuration(LocalDate start, LocalDate end) {
            if (start == null || end == null) return "";

            Period period = Period.between(start, end);
            if (period.getYears() > 0) {
                return period.getYears() + " an" + (period.getYears() > 1 ? "s" : "");
            } else if (period.getMonths() > 0) {
                return period.getMonths() + " mois";
            } else {
                return period.getDays() + " jour" + (period.getDays() > 1 ? "s" : "");
            }
        }
    }
