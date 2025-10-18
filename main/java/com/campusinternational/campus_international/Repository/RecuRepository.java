package com.campusinternational.campus_international.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.campusinternational.campus_international.Entity.Recu;
import com.campusinternational.campus_international.Enums.Pays;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RecuRepository extends JpaRepository<Recu, Long> {

    Optional<Recu> findByReference(String reference);

    List<Recu> findByClientId(Long clientId);

    List<Recu> findByPays(Pays pays);

    List<Recu> findByDateRecuBetween(LocalDate debut, LocalDate fin);

    List<Recu> findByConsultantId(Long consultantId);

    @Query("SELECT r FROM Recu r WHERE r.dateRecu = :date")
    List<Recu> findByToday(@Param("date") LocalDate date);

    @Query("SELECT r FROM Recu r ORDER BY r.createdAt DESC")
    List<Recu> findRecentRecus();

    @Query("SELECT COALESCE(SUM(r.montant), 0) FROM Recu r WHERE r.dateRecu BETWEEN :debut AND :fin")
    Double sumMontantBetweenDates(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);

    @Query("SELECT COALESCE(SUM(r.reste), 0) FROM Recu r WHERE r.reste > 0")
    Double sumTotalReste();

    @Query("SELECT r FROM Recu r WHERE r.reste > 0 ORDER BY r.dateRecu DESC")
    List<Recu> findRecusAvecReste();

    @Query("SELECT MAX(CAST(SUBSTRING(r.reference, LOCATE('/', r.reference) - 4, 4) AS integer)) " +
            "FROM Recu r WHERE r.pays = :pays AND YEAR(r.dateRecu) = :annee")
    Integer findMaxNumeroByPaysAndYear(@Param("pays") Pays pays, @Param("annee") int annee);

    boolean existsByReference(String reference);
}