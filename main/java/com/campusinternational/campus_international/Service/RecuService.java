package com.campusinternational.campus_international.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.campusinternational.campus_international.Dto.RecuDTO;
import com.campusinternational.campus_international.EXCEPTION.ResourceNotFoundException;
import com.campusinternational.campus_international.Entity.Client;
import com.campusinternational.campus_international.Entity.Consultant;
import com.campusinternational.campus_international.Entity.Recu;
import com.campusinternational.campus_international.Enums.Pays;
import com.campusinternational.campus_international.Enums.TypeRecu;
import com.campusinternational.campus_international.Enums.MethodePaiement;
import com.campusinternational.campus_international.Enums.TypeFrais;
import com.campusinternational.campus_international.Repository.ClientRepository;
import com.campusinternational.campus_international.Repository.ConsultantRepository;
import com.campusinternational.campus_international.Repository.RecuRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RecuService {

    private final RecuRepository recuRepository;
    private final ClientRepository clientRepository;
    private final ConsultantRepository consultantRepository;
    private final ReferenceGeneratorService referenceGenerator;
    private final PdfGeneratorService pdfGenerator;

    /**
     * Créer un nouveau reçu
     */
    public RecuDTO creerRecu(RecuDTO recuDTO) {
        log.info("Création d'un nouveau reçu pour le client ID: {}", recuDTO.getClientId());

        // Récupérer le client
        Client client = clientRepository.findById(recuDTO.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client non trouvé"));

        // Récupérer le consultant si présent
        Consultant consultant = null;
        if (recuDTO.getConsultantId() != null) {
            consultant = consultantRepository.findById(recuDTO.getConsultantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Consultant non trouvé"));
        }

        // Générer la référence automatiquement
        String reference = referenceGenerator.genererReference(recuDTO.getPays());

        // Déterminer le type de reçu selon la méthode de paiement
        TypeRecu typeRecu = determinerTypeRecu(recuDTO.getMethodePaiement());

        // Générer la description automatiquement
        String description = genererDescription(recuDTO.getPays(), recuDTO.getTypeFrais());

        // Construire l'entité Reçu
        Recu recu = Recu.builder()
                .reference(reference)
                .dateRecu(LocalDate.now())
                .client(client)
                .pays(recuDTO.getPays())
                .typeFrais(recuDTO.getTypeFrais())
                .description(description)
                .montant(recuDTO.getMontant())
                .reste(recuDTO.getReste() != null ? recuDTO.getReste() : 0.0)
                .methodePaiement(recuDTO.getMethodePaiement())
                .typeRecu(typeRecu)
                .consultant(consultant)
                .notes(recuDTO.getNotes())
                .build();

        // Sauvegarder en BDD
        Recu saved = recuRepository.save(recu);
        log.info("Reçu créé avec succès: Référence={}", saved.getReference());

        // Générer le PDF
        try {
            String pdfPath = pdfGenerator.genererPdfRecu(saved);
            saved.setPdfPath(pdfPath);
            recuRepository.save(saved);
            log.info("PDF généré avec succès: {}", pdfPath);
        } catch (Exception e) {
            log.error("Erreur lors de la génération du PDF", e);
            throw new RuntimeException("Erreur lors de la génération du PDF: " + e.getMessage());
        }

        return convertToDTO(saved);
    }

    /**
     * Récupérer un reçu par ID
     */
    public RecuDTO getRecuById(Long id) {
        Recu recu = recuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reçu non trouvé avec ID: " + id));
        return convertToDTO(recu);
    }

    /**
     * Récupérer un reçu par référence
     */
    public RecuDTO getRecuByReference(String reference) {
        Recu recu = recuRepository.findByReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Reçu non trouvé avec référence: " + reference));
        return convertToDTO(recu);
    }

    /**
     * Lister tous les reçus
     */
    public List<RecuDTO> getAllRecus() {
        return recuRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer les reçus d'un client
     */
    public List<RecuDTO> getRecusByClientId(Long clientId) {
        return recuRepository.findByClientId(clientId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer les reçus du jour
     */
    public List<RecuDTO> getRecusToday() {
        return recuRepository.findByToday(LocalDate.now()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer les reçus récents (limité à 10)
     */
    public List<RecuDTO> getRecentRecus() {
        return recuRepository.findRecentRecus().stream()
                .limit(10)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer les reçus avec reste à payer
     */
    public List<RecuDTO> getRecusAvecReste() {
        return recuRepository.findRecusAvecReste().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer les reçus par pays
     */
    public List<RecuDTO> getRecusByPays(Pays pays) {
        return recuRepository.findByPays(pays).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer les reçus entre deux dates
     */
    public List<RecuDTO> getRecusBetweenDates(LocalDate debut, LocalDate fin) {
        return recuRepository.findByDateRecuBetween(debut, fin).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Calculer le montant total des reçus entre deux dates
     */
    public Double getTotalMontantBetweenDates(LocalDate debut, LocalDate fin) {
        return recuRepository.sumMontantBetweenDates(debut, fin);
    }

    /**
     * Calculer le total des restes à payer
     */
    public Double getTotalReste() {
        return recuRepository.sumTotalReste();
    }

    /**
     * Mettre à jour un reçu
     */
    public RecuDTO updateRecu(Long id, RecuDTO recuDTO) {
        Recu recu = recuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reçu non trouvé"));

        recu.setMontant(recuDTO.getMontant());
        recu.setReste(recuDTO.getReste());
        recu.setNotes(recuDTO.getNotes());

        Recu updated = recuRepository.save(recu);
        return convertToDTO(updated);
    }

    /**
     * Marquer un reçu comme remboursé
     */
    public void marquerCommeRembourse(Long id) {
        Recu recu = recuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reçu non trouvé"));

        recu.setEstRembourse(true);
        recuRepository.save(recu);
        log.info("Reçu marqué comme remboursé: {}", recu.getReference());
    }

    /**
     * Supprimer un reçu
     */
    public void deleteRecu(Long id) {
        if (!recuRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reçu non trouvé");
        }
        recuRepository.deleteById(id);
        log.info("Reçu supprimé: ID={}", id);
    }

    /**
     * Déterminer le type de reçu selon la méthode de paiement
     */
    private TypeRecu determinerTypeRecu(MethodePaiement methode) {
        return switch (methode) {
            case ESPECE, CHEQUE -> TypeRecu.SUR_PLACE;
            case VIREMENT, VERSEMENT -> TypeRecu.A_DISTANCE;
        };
    }

    /**
     * Générer la description selon le pays et le type de frais
     */
    private String genererDescription(Pays pays, TypeFrais typeFrais) {
        return switch (typeFrais) {
            case INSCRIPTION -> "Frais d'inscription pour l'année 2025-2026";
            case BUREAU -> "Frais de bureau";
            case PRE_INSCRIPTION ->
                String.format("Frais de pré-inscription au Centre de langue en %s pour l'année 2025-2026",
                        pays.getLibelle());
            case APPLICATION -> String.format("Frais d'application d'école en %s pour l'année 2025-2026",
                    pays.getLibelle());
            case PARANINFO -> "Frais de l'école PARANINFO et le logement d'un mois";
            default -> typeFrais.getLibelle();
        };
    }

    /**
     * Conversion Entity -> DTO
     */
    private RecuDTO convertToDTO(Recu recu) {
        return RecuDTO.builder()
                .id(recu.getId())
                .reference(recu.getReference())
                .clientId(recu.getClient().getId())
                .clientNom(recu.getClient().getNomComplet())
                .clientCin(recu.getClient().getCin())
                .pays(recu.getPays())
                .typeFrais(recu.getTypeFrais())
                .description(recu.getDescription())
                .montant(recu.getMontant())
                .reste(recu.getReste())
                .methodePaiement(recu.getMethodePaiement())
                .typeRecu(recu.getTypeRecu())
                .consultantId(recu.getConsultant() != null ? recu.getConsultant().getId() : null)
                .consultantNom(recu.getConsultant() != null ? recu.getConsultant().getNomComplet() : null)
                .dateRecu(recu.getDateRecu())
                .notes(recu.getNotes())
                .pdfPath(recu.getPdfPath())
                .estRembourse(recu.getEstRembourse())
                .build();
    }
}
