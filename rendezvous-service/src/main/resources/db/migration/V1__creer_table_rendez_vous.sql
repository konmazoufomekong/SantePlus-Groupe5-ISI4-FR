CREATE TABLE rendez_vous (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    creneau_id BIGINT NOT NULL,
    praticien_id BIGINT NOT NULL,
    date_creneau DATE NOT NULL,
    heure_creneau TIME NOT NULL,
    statut VARCHAR(10) NOT NULL,
    cree_le TIMESTAMPTZ NOT NULL,
    annule_le TIMESTAMPTZ
);

CREATE UNIQUE INDEX ux_rdv_creneau_confirme
ON rendez_vous (creneau_id) WHERE statut = 'CONFIRME';