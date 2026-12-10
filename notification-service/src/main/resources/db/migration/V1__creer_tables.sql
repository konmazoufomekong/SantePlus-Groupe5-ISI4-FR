CREATE TABLE evenement_traite (
    event_id UUID PRIMARY KEY,
    type VARCHAR(50) NOT NULL,
    traite_le TIMESTAMPTZ NOT NULL
);

CREATE TABLE appareil (
    patient_id BIGINT PRIMARY KEY,
    fcm_token VARCHAR(500) NOT NULL
);

CREATE TABLE envoi (
    id BIGSERIAL PRIMARY KEY,
    event_id UUID NOT NULL,
    canal VARCHAR(10) NOT NULL,
    statut VARCHAR(10) NOT NULL,
    date_envoi TIMESTAMPTZ NOT NULL
);