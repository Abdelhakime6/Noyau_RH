package com.example.templateerp.dao.enums;



public enum TypeDeduction {
    CNSS("CNSS"),
    AMO("AMO"),
    CIMR("CIMR"),
    IR("Impôt sur le revenu"),
    AVANCE("Avance sur salaire"),
    PRET("Prêt"),
    ABSENCE("Absence non justifiée"),
    RETARD("Retard"),
    SAISIE_ARRET("Saisie-arrêt"),
    MUTUELLE("Mutuelle"),
    AUTRE("Autre déduction");

    private final String libelle;

    TypeDeduction(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}