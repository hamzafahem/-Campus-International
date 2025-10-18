package com.campusinternational.campus_international.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.campusinternational.campus_international.Entity.Paiement;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    List<Paiement> findByClientId(Long clientId);

    List<Paiement> findByRecuId(Long recuId);

    @Query("SELECT p FROM Paiement p WHERE p.datePaiement BETWEEN :debut AND :fin")
    List<Paiement> findByDatePaiementBetween(
            @Param("debut") LocalDateTime debut,
            @Param("fin") LocalDateTime fin);

    @Query(value = "SELECT COALESCE(SUM(montant), 0.0) FROM paiements WHERE CAST(date_paiement AS DATE) = CURRENT_DATE", nativeQuery = true)
    Double sumMontantToday();
}