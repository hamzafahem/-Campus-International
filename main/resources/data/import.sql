INSERT INTO consultants (nom, prenom, email, telephone, matricule, statut) 
VALUES 
    ('BENNANI', 'Karim', 'k.bennani@campusinternational.ma', '0661234567', 'CONS001', 'ACTIF'),
    ('ALAOUI', 'Fatima', 'f.alaoui@campusinternational.ma', '0662345678', 'CONS002', 'ACTIF'),
    ('IDRISSI', 'Mohamed', 'm.idrissi@campusinternational.ma', '0663456789', 'CONS003', 'ACTIF');

-- Insertion de clients de test
INSERT INTO clients (nom_complet, cin, telephone, email, ville, pays_destination, statut, consultant_id, created_at, updated_at)
VALUES 
    ('SARA SABER', 'BJ485499', '0661111111', 'sara.saber@email.com', 'Casablanca', 'FRANCE', 'ACTIF', 1, NOW(), NOW()),
    ('BADAI BOUBKER', 'I79953', '0662222222', 'badai.boubker@email.com', 'Rabat', 'ESPAGNE', 'ACTIF', 2, NOW(), NOW()),
    ('LOUJAINE ERRABIE', 'HH49443', '0663333333', 'loujaine.errabie@email.com', 'Marrakech', 'CHINE', 'ACTIF', 3, NOW(), NOW());