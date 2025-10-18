package com.campusinternational.campus_international.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.campusinternational.campus_international.Dto.RecuDTO;
import com.campusinternational.campus_international.Enums.Pays;
import com.campusinternational.campus_international.Service.RecuService;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST API Controller pour les reçus
 * Base URL: /api/recus
 */
@RestController
@RequestMapping("/api/recus")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*") // À ajuster selon tes besoins
public class RecuRestController {

    private final RecuService recuService;

    /**
     * GET /api/recus - Liste tous les reçus
     * Supporte pagination et tri
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllRecus(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        try {
            Sort sort = direction.equalsIgnoreCase("asc")
                    ? Sort.by(sortBy).ascending()
                    : Sort.by(sortBy).descending();

            Pageable pageable = PageRequest.of(page, size, sort);
            List<RecuDTO> recus = recuService.getAllRecus();

            // Pagination manuelle (ou tu peux modifier le service pour supporter Page)
            int start = Math.min((int) pageable.getOffset(), recus.size());
            int end = Math.min((start + pageable.getPageSize()), recus.size());
            List<RecuDTO> pageContent = recus.subList(start, end);

            Map<String, Object> response = new HashMap<>();
            response.put("recus", pageContent);
            response.put("currentPage", page);
            response.put("totalItems", recus.size());
            response.put("totalPages", (int) Math.ceil((double) recus.size() / size));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération des reçus", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/recus/{id} - Récupérer un reçu par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getRecuById(@PathVariable Long id) {
        try {
            RecuDTO recu = recuService.getRecuById(id);
            return ResponseEntity.ok(recu);
        } catch (Exception e) {
            log.error("Reçu non trouvé: {}", id, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Reçu non trouvé avec l'ID: " + id));
        }
    }

    /**
     * POST /api/recus - Créer un nouveau reçu
     */
    @PostMapping
    public ResponseEntity<?> createRecu(@Valid @RequestBody RecuDTO recuDTO) {
        try {
            log.info("Création d'un nouveau reçu via API");
            RecuDTO created = recuService.creerRecu(recuDTO);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", "Reçu créé avec succès",
                    "recu", created));
        } catch (Exception e) {
            log.error("Erreur lors de la création du reçu", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * PUT /api/recus/{id} - Mettre à jour un reçu
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRecu(
            @PathVariable Long id,
            @Valid @RequestBody RecuDTO recuDTO) {
        try {
            RecuDTO updated = recuService.updateRecu(id, recuDTO);
            return ResponseEntity.ok(Map.of(
                    "message", "Reçu mis à jour avec succès",
                    "recu", updated));
        } catch (Exception e) {
            log.error("Erreur lors de la mise à jour du reçu", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * DELETE /api/recus/{id} - Supprimer un reçu
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRecu(@PathVariable Long id) {
        try {
            recuService.deleteRecu(id);
            return ResponseEntity.ok(Map.of(
                    "message", "Reçu supprimé avec succès"));
        } catch (Exception e) {
            log.error("Erreur lors de la suppression du reçu", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/recus/client/{clientId} - Reçus d'un client
     */

    /**
     * GET /api/recus/pays/{pays} - Reçus par pays
     */
    @GetMapping("/pays/{pays}")
    public ResponseEntity<?> getRecusByPays(@PathVariable Pays pays) {
        try {
            List<RecuDTO> recus = recuService.getRecusByPays(pays);
            return ResponseEntity.ok(Map.of(
                    "pays", pays.getLibelle(),
                    "count", recus.size(),
                    "recus", recus));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/recus/avec-reste - Reçus avec reste à payer
     */
    @GetMapping("/avec-reste")
    public ResponseEntity<?> getRecusAvecReste() {
        try {
            List<RecuDTO> recus = recuService.getRecusAvecReste();
            Double totalReste = recus.stream()
                    .mapToDouble(RecuDTO::getReste)
                    .sum();

            return ResponseEntity.ok(Map.of(
                    "count", recus.size(),
                    "totalReste", totalReste,
                    "recus", recus));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/recus/recent - Reçus récents
     */
    @GetMapping("/recent")
    public ResponseEntity<?> getRecentRecus(
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<RecuDTO> recus = recuService.getRecentRecus();
            List<RecuDTO> limitedRecus = recus.stream()
                    .limit(limit)
                    .toList();

            return ResponseEntity.ok(Map.of(
                    "count", limitedRecus.size(),
                    "recus", limitedRecus));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/recus/date-range - Reçus par période
     */

    /**
     * POST /api/recus/{id}/rembourser - Marquer comme remboursé
     */
    @PostMapping("/{id}/rembourser")
    public ResponseEntity<?> marquerRembourse(@PathVariable Long id) {
        try {
            recuService.marquerCommeRembourse(id);
            return ResponseEntity.ok(Map.of(
                    "message", "Reçu marqué comme remboursé",
                    "recuId", id));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/recus/stats - Statistiques des reçus
     */
    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        try {
            List<RecuDTO> allRecus = recuService.getAllRecus();

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalRecus", allRecus.size());
            stats.put("totalMontant", allRecus.stream()
                    .mapToDouble(RecuDTO::getMontant).sum());
            stats.put("totalReste", allRecus.stream()
                    .mapToDouble(RecuDTO::getReste).sum());
            stats.put("recusAvecReste", allRecus.stream()
                    .filter(r -> r.getReste() > 0).count());
            stats.put("recusRembourses", allRecus.stream()
                    .filter(RecuDTO::getEstRembourse).count());

            // Stats par pays
            Map<String, Long> parPays = new HashMap<>();
            for (Pays pays : Pays.values()) {
                long count = allRecus.stream()
                        .filter(r -> r.getPays() == pays)
                        .count();
                if (count > 0) {
                    parPays.put(pays.getLibelle(), count);
                }
            }
            stats.put("parPays", parPays);

            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/recus/search - Recherche de reçus
     */

}