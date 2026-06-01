-- Données d'initialisation pour la table cultures
-- Plantes: Tomate, Menthe, Basilic, Fraise, Persil, Concombre, Laitue

-- D'abord, vérifier et insérer les types de sol si nécessaire
INSERT INTO types_sol (nom_sol, capacite_retention, coefficient_drainage, multiplicateur_eau) VALUES
('limoneux', 0.65, 0.5, 1.0),
('sableux', 0.25, 0.9, 1.4),
('argileux', 0.85, 0.3, 0.8)
ON DUPLICATE KEY UPDATE nom_sol = nom_sol;

-- Insérer les plantes si elles n'existent pas déjà
INSERT INTO plantes (nom, categorie, image) VALUES
('Tomate', 'Légumes', '🍅'),
('Menthe', 'Herbes', '🌿'),
('Basilic', 'Herbes', '🌿'),
('Fraise', 'Fruits', '🍓'),
('Persil', 'Herbes', '🌿'),
('Concombre', 'Légumes', '🥒'),
('Laitue', 'Légumes', '🥬')
ON DUPLICATE KEY UPDATE nom = nom;

-- Insérer les cultures avec leurs paramètres
INSERT INTO cultures (nom_plante, plante_id, type_culture, besoin_eau, seuil_humidite_min, seuil_humidite_max, duree_arrosage, frequence, type_sol_nom, type_sol_id) 
SELECT 
    'Tomate' as nom_plante,
    p.id as plante_id,
    'Tomate' as type_culture,
    5.0 as besoin_eau,
    60.0 as seuil_humidite_min,
    80.0 as seuil_humidite_max,
    25 as duree_arrosage,
    'QUOTIDIEN' as frequence,
    'limoneux' as type_sol_nom,
    ts.id as type_sol_id
FROM plantes p, types_sol ts 
WHERE p.nom = 'Tomate' AND ts.nom_sol = 'limoneux'
ON DUPLICATE KEY UPDATE nom_plante = nom_plante;

INSERT INTO cultures (nom_plante, plante_id, type_culture, besoin_eau, seuil_humidite_min, seuil_humidite_max, duree_arrosage, frequence, type_sol_nom, type_sol_id) 
SELECT 
    'Menthe' as nom_plante,
    p.id as plante_id,
    'Menthe' as type_culture,
    3.5 as besoin_eau,
    50.0 as seuil_humidite_min,
    80.0 as seuil_humidite_max,
    15 as duree_arrosage,
    'QUOTIDIEN' as frequence,
    'limoneux' as type_sol_nom,
    ts.id as type_sol_id
FROM plantes p, types_sol ts 
WHERE p.nom = 'Menthe' AND ts.nom_sol = 'limoneux'
ON DUPLICATE KEY UPDATE nom_plante = nom_plante;

INSERT INTO cultures (nom_plante, plante_id, type_culture, besoin_eau, seuil_humidite_min, seuil_humidite_max, duree_arrosage, frequence, type_sol_nom, type_sol_id) 
SELECT 
    'Basilic' as nom_plante,
    p.id as plante_id,
    'Basilic' as type_culture,
    4.0 as besoin_eau,
    45.0 as seuil_humidite_min,
    70.0 as seuil_humidite_max,
    20 as duree_arrosage,
    'QUOTIDIEN' as frequence,
    'sableux' as type_sol_nom,
    ts.id as type_sol_id
FROM plantes p, types_sol ts 
WHERE p.nom = 'Basilic' AND ts.nom_sol = 'sableux'
ON DUPLICATE KEY UPDATE nom_plante = nom_plante;

INSERT INTO cultures (nom_plante, plante_id, type_culture, besoin_eau, seuil_humidite_min, seuil_humidite_max, duree_arrosage, frequence, type_sol_nom, type_sol_id) 
SELECT 
    'Fraise' as nom_plante,
    p.id as plante_id,
    'Fraise' as type_culture,
    4.5 as besoin_eau,
    60.0 as seuil_humidite_min,
    80.0 as seuil_humidite_max,
    25 as duree_arrosage,
    'QUOTIDIEN' as frequence,
    'sableux' as type_sol_nom,
    ts.id as type_sol_id
FROM plantes p, types_sol ts 
WHERE p.nom = 'Fraise' AND ts.nom_sol = 'sableux'
ON DUPLICATE KEY UPDATE nom_plante = nom_plante;

INSERT INTO cultures (nom_plante, plante_id, type_culture, besoin_eau, seuil_humidite_min, seuil_humidite_max, duree_arrosage, frequence, type_sol_nom, type_sol_id) 
SELECT 
    'Persil' as nom_plante,
    p.id as plante_id,
    'Persil' as type_culture,
    3.0 as besoin_eau,
    50.0 as seuil_humidite_min,
    75.0 as seuil_humidite_max,
    15 as duree_arrosage,
    'QUOTIDIEN' as frequence,
    'limoneux' as type_sol_nom,
    ts.id as type_sol_id
FROM plantes p, types_sol ts 
WHERE p.nom = 'Persil' AND ts.nom_sol = 'limoneux'
ON DUPLICATE KEY UPDATE nom_plante = nom_plante;

INSERT INTO cultures (nom_plante, plante_id, type_culture, besoin_eau, seuil_humidite_min, seuil_humidite_max, duree_arrosage, frequence, type_sol_nom, type_sol_id) 
SELECT 
    'Concombre' as nom_plante,
    p.id as plante_id,
    'Concombre' as type_culture,
    6.0 as besoin_eau,
    65.0 as seuil_humidite_min,
    85.0 as seuil_humidite_max,
    30 as duree_arrosage,
    'QUOTIDIEN' as frequence,
    'limoneux' as type_sol_nom,
    ts.id as type_sol_id
FROM plantes p, types_sol ts 
WHERE p.nom = 'Concombre' AND ts.nom_sol = 'limoneux'
ON DUPLICATE KEY UPDATE nom_plante = nom_plante;

INSERT INTO cultures (nom_plante, plante_id, type_culture, besoin_eau, seuil_humidite_min, seuil_humidite_max, duree_arrosage, frequence, type_sol_nom, type_sol_id) 
SELECT 
    'Laitue' as nom_plante,
    p.id as plante_id,
    'Laitue' as type_culture,
    4.0 as besoin_eau,
    65.0 as seuil_humidite_min,
    85.0 as seuil_humidite_max,
    20 as duree_arrosage,
    'QUOTIDIEN' as frequence,
    'limoneux' as type_sol_nom,
    ts.id as type_sol_id
FROM plantes p, types_sol ts 
WHERE p.nom = 'Laitue' AND ts.nom_sol = 'limoneux'
ON DUPLICATE KEY UPDATE nom_plante = nom_plante;
