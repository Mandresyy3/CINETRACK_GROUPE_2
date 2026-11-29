-- ============================================================
-- CineTrack : script de création de la base de données
-- À exécuter dans une base vide (ex : "cinetrack") avec le
-- Query Tool de pgAdmin (ouvrir le fichier puis F5).
-- Peut être relancé : il supprime et recrée les tables.
-- ============================================================

-- Nettoyage (permet de relancer le script)
DROP TABLE IF EXISTS billets CASCADE;
DROP TABLE IF EXISTS reservations CASCADE;
DROP TABLE IF EXISTS avis CASCADE;
DROP TABLE IF EXISTS tarifs CASCADE;
DROP TABLE IF EXISTS clients CASCADE;
DROP TABLE IF EXISTS seances CASCADE;
DROP TABLE IF EXISTS salles CASCADE;
DROP TABLE IF EXISTS films CASCADE;
DROP TABLE IF EXISTS audit_log CASCADE;
DROP TABLE IF EXISTS utilisateur CASCADE;
DROP FUNCTION IF EXISTS fn_audit_log() CASCADE;
DROP FUNCTION IF EXISTS maj_places_dispo() CASCADE;
DROP FUNCTION IF EXISTS creer_reservation() CASCADE;
DROP FUNCTION IF EXISTS annuler_reservation() CASCADE;

-- ------------------------------------------------------------
-- Tables de référence (utilisateurs internes)
-- ------------------------------------------------------------
CREATE TABLE utilisateur (
    id          SERIAL PRIMARY KEY,
    login       VARCHAR(50)  NOT NULL UNIQUE,
    motdepasse  VARCHAR(255) NOT NULL,   -- haché BCrypt
    admin       BOOLEAN      NOT NULL DEFAULT FALSE,
    actif       BOOLEAN      NOT NULL DEFAULT TRUE,
    echecs_connexion INT NOT NULL DEFAULT 0,
    verrouille_jusqu TIMESTAMPTZ
);

-- ------------------------------------------------------------
-- Catalogue & Programmation
-- ------------------------------------------------------------
CREATE TABLE films (
    id        SERIAL PRIMARY KEY,
    titre     VARCHAR(150) NOT NULL,
    genre     VARCHAR(50),
    duree     INTEGER      NOT NULL CHECK (duree > 0),
    note      NUMERIC(3,1) CHECK (note >= 0 AND note <= 10),
    synopsis  TEXT
);

CREATE TABLE salles (
    id         SERIAL PRIMARY KEY,
    nom        VARCHAR(50) NOT NULL UNIQUE,
    capacite   INTEGER     NOT NULL CHECK (capacite > 0),
    equipment  VARCHAR(50)[]
);

CREATE TABLE seances (
    id           SERIAL PRIMARY KEY,
    idfilm       INTEGER NOT NULL REFERENCES films(id)  ON DELETE CASCADE,
    idsalle      INTEGER NOT NULL REFERENCES salles(id) ON DELETE CASCADE,
    dateseance   DATE    NOT NULL,
    heure        TIME    NOT NULL,
    placesdispo  INTEGER NOT NULL CHECK (placesdispo >= 0),
    UNIQUE (idsalle, dateseance, heure)  -- empêche double résa même créneau
);

-- Index sur les clés étrangères (jointures plus rapides)
CREATE INDEX idx_seances_idfilm  ON seances(idfilm);
CREATE INDEX idx_seances_idsalle ON seances(idsalle);
CREATE INDEX idx_seances_date    ON seances(dateseance);

-- ------------------------------------------------------------
-- BILLETTERIE : Clients, Tarifs, Réservations, Billets
-- ------------------------------------------------------------

-- Clients (spectateurs)
CREATE TABLE clients (
    id           SERIAL PRIMARY KEY,
    nom          VARCHAR(100) NOT NULL,
    prenom       VARCHAR(100) NOT NULL,
    email        VARCHAR(150),
    telephone    VARCHAR(20),
    date_creation TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Catégories tarifaires (4 types imposés par le cahier)
CREATE TABLE tarifs (
    id            SERIAL PRIMARY KEY,
    code          VARCHAR(20) NOT NULL UNIQUE,        -- 'PLEIN', 'REDUIT', 'ETUDIANT', 'ABONNE'
    libelle       VARCHAR(50) NOT NULL,               -- 'Plein tarif', 'Tarif réduit', ...
    prix_unitaire NUMERIC(6,2) NOT NULL CHECK (prix_unitaire >= 0),
    actif         BOOLEAN NOT NULL DEFAULT TRUE
);

-- Réservations (une réservation = un client + une séance + un tarif + nb places)
CREATE TABLE reservations (
    id            SERIAL PRIMARY KEY,
    idclient      INTEGER NOT NULL REFERENCES clients(id) ON DELETE RESTRICT,
    idseance      INTEGER NOT NULL REFERENCES seances(id) ON DELETE RESTRICT,
    idtarif       INTEGER NOT NULL REFERENCES tarifs(id) ON DELETE RESTRICT,
    nb_places     INTEGER NOT NULL CHECK (nb_places > 0),
    montant_total NUMERIC(8,2) NOT NULL CHECK (montant_total >= 0),
    statut        VARCHAR(20) NOT NULL DEFAULT 'CONFIRMEE'  -- CONFIRMEE, ANNULEE
        CHECK (statut IN ('CONFIRMEE', 'ANNULEE')),
    date_reservation TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    idutilisateur INTEGER REFERENCES utilisateur(id)  -- caissier qui a fait la résa
);

-- Billets (un par place réservée, numéro unique)
CREATE TABLE billets (
    id           SERIAL PRIMARY KEY,
    idreservation INTEGER NOT NULL REFERENCES reservations(id) ON DELETE CASCADE,
    numero       VARCHAR(30) NOT NULL UNIQUE,         -- ex: 'BIL-20261120-000123'
    qr_code      TEXT,                                -- optionnel : data URI ou base64
    date_emission TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Avis clients sur les films (après séance)
CREATE TABLE avis (
    id          SERIAL PRIMARY KEY,
    idfilm      INTEGER NOT NULL REFERENCES films(id) ON DELETE CASCADE,
    idclient    INTEGER NOT NULL REFERENCES clients(id) ON DELETE CASCADE,
    note        INTEGER NOT NULL CHECK (note BETWEEN 1 AND 5),
    commentaire TEXT,
    date_avis   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (idfilm, idclient)  -- un avis par client par film
);

-- Index utiles billetterie
CREATE INDEX idx_reservations_client  ON reservations(idclient);
CREATE INDEX idx_reservations_seance  ON reservations(idseance);
CREATE INDEX idx_reservations_date    ON reservations(date_reservation);
CREATE INDEX idx_billets_reservation  ON billets(idreservation);
CREATE INDEX idx_avis_film            ON avis(idfilm);

-- ------------------------------------------------------------
-- Audit log (existant, étendu aux nouvelles tables)
-- ------------------------------------------------------------
CREATE TABLE audit_log (
    id          BIGSERIAL PRIMARY KEY,
    table_name  VARCHAR(50) NOT NULL,
    record_id   INTEGER NOT NULL,
    action      VARCHAR(10) NOT NULL CHECK (action IN ('INSERT','UPDATE','DELETE')),
    user_id     INTEGER REFERENCES utilisateur(id),
    login       VARCHAR(50),
    old_data    JSONB,
    new_data    JSONB,
    date_action TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_audit_table_record ON audit_log(table_name, record_id);
CREATE INDEX idx_audit_user_date    ON audit_log(user_id, date_action);

-- ------------------------------------------------------------
-- Fonction d'audit (réutilise app.current_user_id)
-- ------------------------------------------------------------
CREATE OR REPLACE FUNCTION fn_audit_log() RETURNS trigger
    LANGUAGE plpgsql
AS $$
DECLARE
    v_user_id INT;
    v_login   VARCHAR(50);
BEGIN
    BEGIN
        v_user_id := current_setting('app.current_user_id', true)::INT;
    EXCEPTION WHEN OTHERS THEN
        v_user_id := NULL;
    END;

    IF v_user_id IS NOT NULL AND v_user_id <= 0 THEN
        v_user_id := NULL;
    END IF;

    -- Récupérer le login si user_id connu
    IF v_user_id IS NOT NULL THEN
        SELECT login INTO v_login FROM utilisateur WHERE id = v_user_id;
    END IF;

    IF TG_OP = 'INSERT' THEN
        INSERT INTO audit_log(table_name, record_id, action, user_id, login, old_data, new_data)
        VALUES (TG_TABLE_NAME, NEW.id, 'INSERT', v_user_id, v_login, NULL, to_jsonb(NEW) - 'motdepasse');
        RETURN NEW;

    ELSIF TG_OP = 'UPDATE' THEN
        INSERT INTO audit_log(table_name, record_id, action, user_id, login, old_data, new_data)
        VALUES (TG_TABLE_NAME, NEW.id, 'UPDATE', v_user_id, v_login, to_jsonb(OLD) - 'motdepasse', to_jsonb(NEW) - 'motdepasse');
        RETURN NEW;

    ELSIF TG_OP = 'DELETE' THEN
        INSERT INTO audit_log(table_name, record_id, action, user_id, login, old_data, new_data)
        VALUES (TG_TABLE_NAME, OLD.id, 'DELETE', v_user_id, v_login, to_jsonb(OLD) - 'motdepasse', NULL);
        RETURN OLD;
    END IF;

    RETURN NULL;
END;
$$;

-- Triggers d'audit sur toutes les tables métier
CREATE TRIGGER trg_audit_utilisateur
    AFTER INSERT OR UPDATE OR DELETE ON utilisateur
    FOR EACH ROW EXECUTE FUNCTION fn_audit_log();

CREATE TRIGGER trg_audit_films
    AFTER INSERT OR UPDATE OR DELETE ON films
    FOR EACH ROW EXECUTE FUNCTION fn_audit_log();

CREATE TRIGGER trg_audit_salles
    AFTER INSERT OR UPDATE OR DELETE ON salles
    FOR EACH ROW EXECUTE FUNCTION fn_audit_log();

CREATE TRIGGER trg_audit_seances
    AFTER INSERT OR UPDATE OR DELETE ON seances
    FOR EACH ROW EXECUTE FUNCTION fn_audit_log();

CREATE TRIGGER trg_audit_clients
    AFTER INSERT OR UPDATE OR DELETE ON clients
    FOR EACH ROW EXECUTE FUNCTION fn_audit_log();

CREATE TRIGGER trg_audit_tarifs
    AFTER INSERT OR UPDATE OR DELETE ON tarifs
    FOR EACH ROW EXECUTE FUNCTION fn_audit_log();

CREATE TRIGGER trg_audit_reservations
    AFTER INSERT OR UPDATE OR DELETE ON reservations
    FOR EACH ROW EXECUTE FUNCTION fn_audit_log();

CREATE TRIGGER trg_audit_billets
    AFTER INSERT OR UPDATE OR DELETE ON billets
    FOR EACH ROW EXECUTE FUNCTION fn_audit_log();

CREATE TRIGGER trg_audit_avis
    AFTER INSERT OR UPDATE OR DELETE ON avis
    FOR EACH ROW EXECUTE FUNCTION fn_audit_log();

-- ------------------------------------------------------------
-- TRIGGER : Mise à jour automatique placesdispo (exigence RP2)
-- ------------------------------------------------------------
CREATE OR REPLACE FUNCTION maj_places_dispo() RETURNS trigger
    LANGUAGE plpgsql
AS $$
BEGIN
    IF TG_OP = 'INSERT' AND NEW.statut = 'CONFIRMEE' THEN
        UPDATE seances
        SET placesdispo = placesdispo - NEW.nb_places
        WHERE id = NEW.idseance;
        RETURN NEW;

    ELSIF TG_OP = 'UPDATE' THEN
        -- Passage CONFIRMEE -> ANNULEE : on remet les places
        IF OLD.statut = 'CONFIRMEE' AND NEW.statut = 'ANNULEE' THEN
            UPDATE seances
            SET placesdispo = placesdispo + OLD.nb_places
            WHERE id = OLD.idseance;
        -- Passage ANNULEE -> CONFIRMEE (réactivation) : on retire les places
        ELSIF OLD.statut = 'ANNULEE' AND NEW.statut = 'CONFIRMEE' THEN
            UPDATE seances
            SET placesdispo = placesdispo - NEW.nb_places
            WHERE id = NEW.idseance;
        END IF;
        RETURN NEW;

    ELSIF TG_OP = 'DELETE' THEN
        -- Suppression d'une réservation confirmée = on remet les places
        IF OLD.statut = 'CONFIRMEE' THEN
            UPDATE seances
            SET placesdispo = placesdispo + OLD.nb_places
            WHERE id = OLD.idseance;
        END IF;
        RETURN OLD;
    END IF;

    RETURN NULL;
END;
$$;

CREATE TRIGGER trg_maj_places_dispo
    AFTER INSERT OR UPDATE OR DELETE ON reservations
    FOR EACH ROW EXECUTE FUNCTION maj_places_dispo();

-- ------------------------------------------------------------
-- PROCÉDURE STOCKÉE : Créer une réservation avec vérifs (exigence RP2)
-- ------------------------------------------------------------
CREATE OR REPLACE FUNCTION creer_reservation(
    p_idclient   INT,
    p_idseance   INT,
    p_idtarif    INT,
    p_nb_places  INT,
    p_idutilisateur INT  -- caissier connecté
) RETURNS TABLE(
    id_reservation INT,
    numero_billet  VARCHAR(30),
    montant_total  NUMERIC(8,2)
) AS $$
DECLARE
    v_places_dispo INT;
    v_prix_unitaire NUMERIC(6,2);
    v_montant_total NUMERIC(8,2);
    v_idreservation INT;
    v_numero_billet VARCHAR(30);
    v_date_jour DATE := CURRENT_DATE;
    v_seq INT;
BEGIN
    -- 1. Vérifier places disponibles
    SELECT placesdispo INTO v_places_dispo FROM seances WHERE id = p_idseance FOR UPDATE;
    IF v_places_dispo IS NULL THEN
        RAISE EXCEPTION 'Séance introuvable (id=%)', p_idseance;
    END IF;
    IF v_places_dispo < p_nb_places THEN
        RAISE EXCEPTION 'Places insuffisantes : % dispo, % demandées', v_places_dispo, p_nb_places;
    END IF;

    -- 2. Récupérer prix unitaire
    SELECT prix_unitaire INTO v_prix_unitaire FROM tarifs WHERE id = p_idtarif AND actif = TRUE;
    IF v_prix_unitaire IS NULL THEN
        RAISE EXCEPTION 'Tarif introuvable ou inactif (id=%)', p_idtarif;
    END IF;

    -- 3. Calculer montant
    v_montant_total := v_prix_unitaire * p_nb_places;

    -- 4. Insérer la réservation (le trigger maj_places_dispo décrémentera placesdispo)
    INSERT INTO reservations (idclient, idseance, idtarif, nb_places, montant_total, idutilisateur)
    VALUES (p_idclient, p_idseance, p_idtarif, p_nb_places, v_montant_total, p_idutilisateur)
    RETURNING id INTO v_idreservation;

    -- 5. Générer un numéro de billet unique par place
    -- Format : BIL-YYYYMMDD-XXXXXX (6 chiffres séquence)
    SELECT COALESCE(MAX(CAST(SUBSTRING(numero FROM '\d{6}$') AS INT)), 0) + 1
    INTO v_seq
    FROM billets
    WHERE numero LIKE 'BIL-' || TO_CHAR(v_date_jour, 'YYYYMMDD') || '-%';

    FOR i IN 1..p_nb_places LOOP
        v_numero_billet := 'BIL-' || TO_CHAR(v_date_jour, 'YYYYMMDD') || '-' || LPAD((v_seq + i - 1)::TEXT, 6, '0');
        INSERT INTO billets (idreservation, numero) VALUES (v_idreservation, v_numero_billet);
    END LOOP;

    -- 6. Retourner les infos (premier billet comme référence)
    SELECT numero INTO v_numero_billet FROM billets WHERE idreservation = v_idreservation ORDER BY id LIMIT 1;

    RETURN QUERY SELECT v_idreservation, v_numero_billet, v_montant_total;
END;
$$ LANGUAGE plpgsql;

-- ------------------------------------------------------------
-- PROCÉDURE STOCKÉE : Annuler une réservation (exigence RP2)
-- ------------------------------------------------------------
CREATE OR REPLACE FUNCTION annuler_reservation(p_idreservation INT, p_idutilisateur INT)
RETURNS VOID AS $$
DECLARE
    v_statut VARCHAR(20);
BEGIN
    SELECT statut INTO v_statut FROM reservations WHERE id = p_idreservation FOR UPDATE;
    IF v_statut IS NULL THEN
        RAISE EXCEPTION 'Réservation introuvable (id=%)', p_idreservation;
    END IF;
    IF v_statut = 'ANNULEE' THEN
        RAISE EXCEPTION 'Réservation déjà annulée';
    END IF;

    -- Le trigger maj_places_dispo remettra les places dispo
    UPDATE reservations
    SET statut = 'ANNULEE'
    WHERE id = p_idreservation;
END;
$$ LANGUAGE plpgsql;

-- ------------------------------------------------------------
-- VUE : Note moyenne par film (pour affichage catalogue)
-- ------------------------------------------------------------
CREATE OR REPLACE VIEW v_film_note_moyenne AS
SELECT
    f.id,
    f.titre,
    f.genre,
    f.duree,
    f.note AS note_critique,         -- note "critique" existante
    ROUND(AVG(a.note)::numeric, 1) AS note_moyenne_clients,
    COUNT(a.id) AS nb_avis
FROM films f
LEFT JOIN avis a ON a.idfilm = f.id
GROUP BY f.id, f.titre, f.genre, f.duree, f.note;

-- ------------------------------------------------------------
-- VUE : Taux d'occupation par séance (pour stats)
-- ------------------------------------------------------------
CREATE OR REPLACE VIEW v_seance_taux_occupation AS
SELECT
    s.id,
    f.titre AS film,
    sa.nom AS salle,
    sa.capacite,
    s.dateseance,
    s.heure,
    s.placesdispo,
    (sa.capacite - s.placesdispo) AS places_vendues,
    ROUND(100.0 * (sa.capacite - s.placesdispo) / sa.capacite, 1) AS taux_occupation_pct
FROM seances s
JOIN films f ON f.id = s.idfilm
JOIN salles sa ON sa.id = s.idsalle;

-- ------------------------------------------------------------
-- VUE : Chiffre d'affaires par période (pour stats)
-- ------------------------------------------------------------
CREATE OR REPLACE VIEW v_ca_periode AS
SELECT
    DATE_TRUNC('day', r.date_reservation)::DATE AS jour,
    SUM(r.montant_total) AS ca_jour,
    COUNT(DISTINCT r.id) AS nb_reservations,
    SUM(r.nb_places) AS nb_places_vendues
FROM reservations r
WHERE r.statut = 'CONFIRMEE'
GROUP BY DATE_TRUNC('day', r.date_reservation)
ORDER BY jour DESC;

-- ------------------------------------------------------------
-- Données de départ (insérées AVANT les triggers pour ne pas
-- remplir audit_log avec les données de test)
-- ------------------------------------------------------------

-- Compte de test : login = admin / mot de passe = admin123
-- (mot de passe stocké en clair pour tests)
INSERT INTO utilisateur (login, motdepasse, admin) VALUES
    ('admin', 'admin123', TRUE),
    ('caissier', 'admin123', FALSE);

-- Films de test
INSERT INTO films (titre, genre, duree, note, synopsis) VALUES
    ('Inception', 'Science-fiction', 148, 8.8,
     'Un voleur s''infiltre dans les rêves pour dérober des secrets.'),
    ('Le Fabuleux Destin d''Amélie Poulain', 'Comédie', 122, 8.3,
     'Une jeune femme parisienne change discrètement la vie de ceux qui l''entourent.'),
    ('Le Seigneur des Anneaux : La Communauté de l''Anneau', 'Fantastique', 178, 8.9,
     'Un hobbit doit détruire l''Anneau Unique avant qu''il ne tombe entre les mains de Sauron.');

-- Salles
INSERT INTO salles (nom, capacite, equipment) VALUES
    ('Salle 1', 120, ARRAY['3D', 'Dolby Atmos']),
    ('Salle 2',  80, ARRAY['2D']),
    ('Salle 3',  50, ARRAY['2D', 'VF']);

-- Tarifs (4 catégories imposées)
INSERT INTO tarifs (code, libelle, prix_unitaire, actif) VALUES
    ('PLEIN',     'Plein tarif',     12.00, TRUE),
    ('REDUIT',    'Tarif réduit',     9.00, TRUE),
    ('ETUDIANT',  'Tarif étudiant',   7.50, TRUE),
    ('ABONNE',    'Abonnement',       6.00, TRUE);

-- Séances (dates futures pour tests)
INSERT INTO seances (idfilm, idsalle, dateseance, heure, placesdispo) VALUES
    (1, 1, CURRENT_DATE + 1, '20:00', 120),
    (2, 2, CURRENT_DATE + 2, '18:30',  80),
    (3, 3, CURRENT_DATE + 3, '15:00',  50),
    (1, 1, CURRENT_DATE + 4, '14:00', 120),
    (2, 2, CURRENT_DATE + 4, '21:00',  80);

-- Clients de test
INSERT INTO clients (nom, prenom, email, telephone) VALUES
    ('Dupont', 'Jean', 'jean.dupont@email.fr', '0612345678'),
    ('Martin', 'Marie', 'marie.martin@email.fr', '0623456789');

-- Réservations de test (via la procédure pour déclencher triggers)
-- SELECT * FROM creer_reservation(1, 1, 1, 2, 1);  -- Jean, séance 1, plein tarif, 2 places, admin
-- SELECT * FROM creer_reservation(2, 2, 3, 1, 2);  -- Marie, séance 2, étudiant, 1 place, caissier

-- Avis de test
INSERT INTO avis (idfilm, idclient, note, commentaire) VALUES
    (1, 1, 5, 'Excellent film, à voir en salle !'),
    (1, 2, 4, 'Très bien mais un peu long.');