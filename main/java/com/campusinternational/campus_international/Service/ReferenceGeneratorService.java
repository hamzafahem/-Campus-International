package com.campusinternational.campus_international.Service;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import com.campusinternational.campus_international.Enums.Pays;
import com.campusinternational.campus_international.Repository.RecuRepository;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ReferenceGeneratorService {

    private final RecuRepository recuRepository;

    /**
     * Génère une référence unique basée sur le pays et l'année
     * Format: {CODE_PAYS}{NUMERO}/{ANNEE}
     * Exemples: ES0832/2025, F148/2025, CHI649/2025
     */
    public String genererReference(Pays pays) {
        int annee = LocalDate.now().getYear();

        // Récupérer le dernier numéro pour ce pays et cette année
        Integer dernierNumero = recuRepository.findMaxNumeroByPaysAndYear(pays, annee);

        // Incrémenter
        int nouveauNumero = (dernierNumero != null) ? dernierNumero + 1 : 1;

        // Formater selon le pays
        String codePays = pays.getCode();
        String numeroFormate = String.format("%04d", nouveauNumero);

        return codePays + numeroFormate + "/" + annee;
    }

    /**
     * Valider si une référence existe déjà
     */
    public boolean referenceExists(String reference) {
        return recuRepository.existsByReference(reference);
    }
}