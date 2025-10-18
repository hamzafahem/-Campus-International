package com.campusinternational.campus_international.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.campusinternational.campus_international.Dto.Consultantdto;
import com.campusinternational.campus_international.EXCEPTION.ResourceNotFoundException;
import com.campusinternational.campus_international.Entity.Consultant;
import com.campusinternational.campus_international.Repository.ConsultantRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ConsultantService {

    private final ConsultantRepository consultantRepository;

    /**
     * Créer un nouveau consultant
     */
    public Consultantdto creerConsultant(Consultantdto consultantDTO) {
        log.info("Création d'un nouveau consultant: {} {}", consultantDTO.getPrenom(), consultantDTO.getNom());

        // Vérifier si le matricule existe
        if (consultantDTO.getMatricule() != null &&
                consultantRepository.existsByMatricule(consultantDTO.getMatricule())) {
            throw new IllegalArgumentException("Un consultant avec ce matricule existe déjà");
        }

        // Générer matricule si non fourni
        String matricule = consultantDTO.getMatricule() != null ? consultantDTO.getMatricule() : genererMatricule();

        Consultant consultant = Consultant.builder()
                .nom(consultantDTO.getNom())
                .prenom(consultantDTO.getPrenom())
                .email(consultantDTO.getEmail())
                .telephone(consultantDTO.getTelephone())
                .matricule(matricule)
                .build();

        Consultant saved = consultantRepository.save(consultant);
        log.info("Consultant créé avec succès: Matricule={}", saved.getMatricule());

        return convertToDTO(saved);
    }

    /**
     * Récupérer un consultant par ID
     */
    public Consultantdto getConsultantById(Long id) {
        Consultant consultant = consultantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consultant non trouvé avec ID: " + id));
        return convertToDTO(consultant);
    }

    /**
     * Lister tous les consultants actifs
     */
    public List<Consultantdto> getAllConsultantsActifs() {
        return consultantRepository.findAllActifs().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Lister tous les consultants
     */
    public List<Consultantdto> getAllConsultants() {
        return consultantRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Mettre à jour un consultant
     */
    public Consultantdto updateConsultant(Long id, Consultantdto consultantDTO) {
        Consultant consultant = consultantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consultant non trouvé"));

        consultant.setNom(consultantDTO.getNom());
        consultant.setPrenom(consultantDTO.getPrenom());
        consultant.setEmail(consultantDTO.getEmail());
        consultant.setTelephone(consultantDTO.getTelephone());

        Consultant updated = consultantRepository.save(consultant);
        return convertToDTO(updated);
    }

    /**
     * Supprimer un consultant
     */
    public void deleteConsultant(Long id) {
        if (!consultantRepository.existsById(id)) {
            throw new ResourceNotFoundException("Consultant non trouvé");
        }
        consultantRepository.deleteById(id);
        log.info("Consultant supprimé: ID={}", id);
    }

    /**
     * Générer un matricule unique
     */
    private String genererMatricule() {
        long count = consultantRepository.count();
        return String.format("CONS%03d", count + 1);
    }

    /**
     * Conversion Entity -> DTO
     */
    private Consultantdto convertToDTO(Consultant consultant) {
        return Consultantdto.builder()
                .id(consultant.getId())
                .nom(consultant.getNom())
                .prenom(consultant.getPrenom())
                .email(consultant.getEmail())
                .telephone(consultant.getTelephone())
                .matricule(consultant.getMatricule())
                .statut(consultant.getStatut())
                .nombreClients(consultant.getNombreClients())
                .totalRecus(consultant.getTotalRecus())
                .build();
    }
}
