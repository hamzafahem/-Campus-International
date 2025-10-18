package com.campusinternational.campus_international.Enums;

import lombok.Getter;

@Getter
public enum MethodePaiement {
    ESPECE("Espèce"),
    CHEQUE("Chèque"),
    VIREMENT("Virement"),
    VERSEMENT("Versement");

    private final String libelle;

    MethodePaiement(String libelle) {
        this.libelle = libelle;
    }
}
