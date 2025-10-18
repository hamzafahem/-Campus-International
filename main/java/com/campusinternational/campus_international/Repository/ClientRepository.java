package com.campusinternational.campus_international.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.campusinternational.campus_international.Entity.Client;
import com.campusinternational.campus_international.Enums.Pays;
import com.campusinternational.campus_international.Enums.StatutClient;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findByCin(String cin);

    List<Client> findByPaysDestination(Pays pays);

    List<Client> findByStatut(StatutClient statut);

    List<Client> findByConsultantId(Long consultantId);

    @Query("SELECT c FROM Client c WHERE " +
            "LOWER(c.nomComplet) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.cin) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.telephone) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Client> searchClients(@Param("keyword") String keyword);

    @Query("SELECT COUNT(c) FROM Client c WHERE c.paysDestination = :pays")
    Long countByPays(@Param("pays") Pays pays);

    boolean existsByCin(String cin);
}
