CREATE TABLE praticien (
    id BIGSERIAL PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    specialite VARCHAR(100) NOT NULL,
    site VARCHAR(100) NOT NULL
);

CREATE TABLE creneau (
    id BIGSERIAL PRIMARY KEY,
    praticien_id BIGINT NOT NULL REFERENCES praticien(id),
    date DATE NOT NULL,
    heure TIME NOT NULL,
    CONSTRAINT uq_creneau UNIQUE (praticien_id, date, heure)
);