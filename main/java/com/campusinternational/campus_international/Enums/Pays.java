package com.campusinternational.campus_international.Enums;

import lombok.Getter;

@Getter
public enum Pays {
    FRANCE("F", "France"),
    ESPAGNE("ES", "Espagne"),
    UK("U", "United Kingdom"),
    CHINE("CHI", "Chine"),
    CHYPRE("C", "Chypre"),
    USA("USA", "États-Unis"),
    CANADA("CA", "Canada"),
    TURQUIE("TR", "Turquie");

    private final String code;
    private final String libelle;

    Pays(String code, String libelle) {
        this.code = code;
        this.libelle = libelle;
    }
}
