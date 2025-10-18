package com.campusinternational.campus_international.Enums;

import lombok.Getter;

@Getter
public enum TypeFrais {
    INSCRIPTION("Frais d'inscription", 2900.0),
    BUREAU("Frais de bureau", 6000.0),
    PRE_INSCRIPTION("Frais de pré-inscription", 2500.0),
    APPLICATION("Frais d'application d'école", 1500.0),
    PARANINFO("Frais Paraninfo", null),
    REMBOURSEMENT("Remboursement", null);

    private final String libelle;
    private final Double montantParDefaut;

    TypeFrais(String libelle, Double montantParDefaut) {
        this.libelle = libelle;
        this.montantParDefaut = montantParDefaut;
    }
}
