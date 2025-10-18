package com.campusinternational.campus_international.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.campusinternational.campus_international.Entity.Consultant;
import com.campusinternational.campus_international.Enums.StatutConsultant;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConsultantRepository extends JpaRepository<Consultant, Long> {

    Optional<Consultant> findByMatricule(String matricule);

    Optional<Consultant> findByEmail(String email);

    List<Consultant> findByStatut(StatutConsultant statut);

    @Query("SELECT c FROM Consultant c WHERE c.statut = 'ACTIF' ORDER BY c.nom ASC")
    List<Consultant> findAllActifs();

    boolean existsByMatricule(String matricule);

    boolean existsByEmail(String email);
}
