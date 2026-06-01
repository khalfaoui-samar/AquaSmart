-- Création de la table systeme_arrosage_state pour remplacer Firebase Realtime Database
CREATE TABLE IF NOT EXISTS systeme_arrosage_state (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id VARCHAR(255) NOT NULL UNIQUE DEFAULT 'default',
    mode_actif VARCHAR(50) NOT NULL DEFAULT 'AUTO',
    pompe_active BOOLEAN NOT NULL DEFAULT FALSE,
    dernier_changement_par VARCHAR(255),
    dernier_changement DATETIME,
    taux_humidite DOUBLE,
    niveau_eau DOUBLE,
    derniere_mesure DATETIME,
    INDEX idx_device_id (device_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insérer l'état par défaut
INSERT INTO systeme_arrosage_state (device_id, mode_actif, pompe_active, dernier_changement)
VALUES ('default', 'AUTO', FALSE, NOW())
ON DUPLICATE KEY UPDATE device_id = device_id;
