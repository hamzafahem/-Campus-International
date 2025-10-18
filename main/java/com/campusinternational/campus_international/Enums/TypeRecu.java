package com.campusinternational.campus_international.Enums;

import lombok.Getter;

@Getter
public enum TypeRecu {
    SUR_PLACE("Sur Place", "Espèce"),
    A_DISTANCE("À Distance", "Virement");

    private final String libelle;
    private final String modePaiementParDefaut;

    TypeRecu(String libelle, String modePaiementParDefaut) {
        this.libelle = libelle;
        this.modePaiementParDefaut = modePaiementParDefaut;
    }
}
