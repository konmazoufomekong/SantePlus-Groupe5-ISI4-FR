CREATE TABLE patient (
    id BIGSERIAL PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    date_naissance DATE NOT NULL,
    telephone VARCHAR(30),
    courriel VARCHAR(150),
    statut VARCHAR(10) NOT NULL DEFAULT 'ACTIF'
);