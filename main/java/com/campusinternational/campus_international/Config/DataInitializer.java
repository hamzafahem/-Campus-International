package com.campusinternational.campus_international.Config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.jdbc.core.JdbcTemplate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public DataInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        // Insertion consultants
        jdbcTemplate.update(
                "INSERT INTO consultants (nom, prenom, email, telephone, matricule, statut) VALUES ('BENNANI', 'Karim', 'k.bennani@campusinternational.ma', '0661234567', 'CONS001', 'ACTIF')");
        jdbcTemplate.update(
                "INSERT INTO consultants (nom, prenom, email, telephone, matricule, statut) VALUES ('ALAOUI', 'Fatima', 'f.alaoui@campusinternational.ma', '0662345678', 'CONS002', 'ACTIF')");
        jdbcTemplate.update(
                "INSERT INTO consultants (nom, prenom, email, telephone, matricule, statut) VALUES ('IDRISSI', 'Mohamed', 'm.idrissi@campusinternational.ma', '0663456789', 'CONS003', 'ACTIF')");

        // Insertion clients
        jdbcTemplate.update(
                "INSERT INTO clients (nom_complet, cin, telephone, email, ville, pays_destination, statut, consultant_id, created_at, updated_at) VALUES ('SARA SABER', 'BJ485499', '0661111111', 'sara.saber@email.com', 'Casablanca', 'FRANCE', 'ACTIF', 1, NOW(), NOW())");
        jdbcTemplate.update(
                "INSERT INTO clients (nom_complet, cin, telephone, email, ville, pays_destination, statut, consultant_id, created_at, updated_at) VALUES ('BADAI BOUBKER', 'I79953', '0662222222', 'badai.boubker@email.com', 'Rabat', 'FRANCE', 'ACTIF', 2, NOW(), NOW())");
        jdbcTemplate.update(
                "INSERT INTO clients (nom_complet, cin, telephone, email, ville, pays_destination, statut, consultant_id, created_at, updated_at) VALUES ('LOUJAINE ERRABIE', 'HH49443', '0663333333', 'loujaine.errabie@email.com', 'FRANCE', 'CHINE', 'ACTIF', 3, NOW(), NOW())");
        jdbcTemplate.update(
                "INSERT INTO clients (nom_complet, cin, telephone, email, ville, pays_destination, statut, consultant_id, created_at, updated_at) VALUES ('AHMED AMRANI', 'JK55432', '0664444444', 'ahmed.amrani@email.com', 'Fès', 'FRANCE', 'ACTIF', 1, NOW(), NOW())");
        jdbcTemplate.update(
                "INSERT INTO clients (nom_complet, cin, telephone, email, ville, pays_destination, statut, consultant_id, created_at, updated_at) VALUES ('FATIMA ZAHRA', 'LM66554', '0665555555', 'fatima.zahra@email.com', 'Casablanca', 'FRANCE', 'ACTIF', 2, NOW(), NOW())");
        jdbcTemplate.update(
                "INSERT INTO clients (nom_complet, cin, telephone, email, ville, pays_destination, statut, consultant_id, created_at, updated_at) VALUES ('OMAR EL IDRISSI', 'NN77889', '0666666666', 'omar.elidrissi@email.com', 'Casablanca', 'FRANCE', 'ACTIF', 1, NOW(), NOW())");
    }
}
