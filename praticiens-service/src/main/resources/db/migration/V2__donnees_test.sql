INSERT INTO praticien (nom, prenom, specialite, site) VALUES
('Fotso', 'Marie', 'Pédiatrie', 'Site Nord'),
('Mballa', 'Paul', 'Cardiologie', 'Site Centre');

INSERT INTO creneau (praticien_id, date, heure) VALUES
(1, '2026-12-14', '08:00'),
(1, '2026-12-14', '08:30'),
(2, '2026-12-15', '09:30');