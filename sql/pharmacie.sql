-- ============================================================
--  Script de création de la base de données : pharmacie
--  MySQL 5.7+ / MariaDB 10.2+ (XAMPP)
--  Comptes de test : admin / admin123  et  pharmacien / pharma123
--  ATTENTION : les DROP TABLE ci-dessous réinitialisent la base.
-- ============================================================
CREATE DATABASE IF NOT EXISTS pharmacie CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pharmacie;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS ligne_approvisionnement;
DROP TABLE IF EXISTS approvisionnement;
DROP TABLE IF EXISTS ligne_vente;
DROP TABLE IF EXISTS vente;
DROP TABLE IF EXISTS medicament;
DROP TABLE IF EXISTS client;
DROP TABLE IF EXISTS fournisseur;
DROP TABLE IF EXISTS utilisateur;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE utilisateur (
    id_utilisateur INT AUTO_INCREMENT PRIMARY KEY,
    login          VARCHAR(50)  NOT NULL UNIQUE,
    mot_de_passe   VARCHAR(64)  NOT NULL,            -- hash SHA-256 (hex)
    nom            VARCHAR(100) NOT NULL,
    role           VARCHAR(20)  NOT NULL DEFAULT 'PHARMACIEN'
) ENGINE=InnoDB;

CREATE TABLE fournisseur (
    id_fournisseur INT AUTO_INCREMENT PRIMARY KEY,
    nom            VARCHAR(100) NOT NULL,
    telephone      VARCHAR(30)  NOT NULL DEFAULT '',
    email          VARCHAR(100) NOT NULL DEFAULT '',
    adresse        VARCHAR(200) NOT NULL DEFAULT ''
) ENGINE=InnoDB;

CREATE TABLE client (
    id_client INT AUTO_INCREMENT PRIMARY KEY,
    nom       VARCHAR(100) NOT NULL,
    prenom    VARCHAR(100) NOT NULL DEFAULT '',
    telephone VARCHAR(30)  NOT NULL DEFAULT '',
    email     VARCHAR(100) NOT NULL DEFAULT '',
    adresse   VARCHAR(200) NOT NULL DEFAULT ''
) ENGINE=InnoDB;

CREATE TABLE medicament (
    id_medicament  INT AUTO_INCREMENT PRIMARY KEY,
    nom            VARCHAR(150)  NOT NULL,
    description    VARCHAR(255)  NOT NULL DEFAULT '',
    prix_unitaire  DECIMAL(10,2) NOT NULL CHECK (prix_unitaire >= 0),
    quantite_stock INT           NOT NULL DEFAULT 0 CHECK (quantite_stock >= 0),
    seuil_minimal  INT           NOT NULL DEFAULT 10 CHECK (seuil_minimal >= 0)
) ENGINE=InnoDB;

CREATE TABLE vente (
    id_vente       INT AUTO_INCREMENT PRIMARY KEY,
    date_vente     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    montant_total  DECIMAL(12,2) NOT NULL DEFAULT 0,
    id_client      INT NULL,
    id_utilisateur INT NULL,
    FOREIGN KEY (id_client)      REFERENCES client(id_client)           ON DELETE RESTRICT,
    FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id_utilisateur) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE ligne_vente (
    id_vente      INT NOT NULL,
    id_medicament INT NOT NULL,
    quantite      INT NOT NULL CHECK (quantite > 0),
    prix_unitaire DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id_vente, id_medicament),
    FOREIGN KEY (id_vente)      REFERENCES vente(id_vente)           ON DELETE CASCADE,
    FOREIGN KEY (id_medicament) REFERENCES medicament(id_medicament) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE approvisionnement (
    id_approvisionnement INT AUTO_INCREMENT PRIMARY KEY,
    date_appro           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_fournisseur       INT NOT NULL,
    id_utilisateur       INT NULL,
    FOREIGN KEY (id_fournisseur) REFERENCES fournisseur(id_fournisseur) ON DELETE RESTRICT,
    FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id_utilisateur) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE ligne_approvisionnement (
    id_approvisionnement INT NOT NULL,
    id_medicament        INT NOT NULL,
    quantite             INT NOT NULL CHECK (quantite > 0),
    prix_achat           DECIMAL(10,2) NOT NULL CHECK (prix_achat >= 0),
    PRIMARY KEY (id_approvisionnement, id_medicament),
    FOREIGN KEY (id_approvisionnement) REFERENCES approvisionnement(id_approvisionnement) ON DELETE CASCADE,
    FOREIGN KEY (id_medicament)        REFERENCES medicament(id_medicament)               ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ---------------------- Données de test ----------------------
INSERT INTO utilisateur (login, mot_de_passe, nom, role) VALUES
 ('admin',      '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Administrateur', 'ADMIN'),
 ('pharmacien', '1c7d7f2a7668a1de0ea8f04a0ce6ff072e14781b052c51ee506a41b05d28b5cb', 'Pharmacien',     'PHARMACIEN');

INSERT INTO fournisseur (nom, telephone, email, adresse) VALUES
 ('Pharma Distribution Atlas', '0524000001', 'contact@atlas-pharma.ma', 'Marrakech'),
 ('MediSud Distribution',      '0522000002', 'ventes@medisud.ma',       'Casablanca'),
 ('Laboratoires Sahara',       '0537000003', 'info@labo-sahara.ma',     'Rabat');

INSERT INTO client (nom, prenom, telephone, email, adresse) VALUES
 ('Alaoui',  'Karim', '0661000001', 'karim.alaoui@mail.com', 'Guéliz, Marrakech'),
 ('Bennani', 'Salma', '0662000002', 'salma.bennani@mail.com', 'Médina, Marrakech'),
 ('Idrissi', 'Omar',  '0663000003', '', 'Massira, Marrakech');

INSERT INTO medicament (nom, description, prix_unitaire, quantite_stock, seuil_minimal) VALUES
 ('Doliprane 1000 mg', 'Paracétamol - boîte de 8',        12.50, 80, 20),
 ('Amoxicilline 500 mg','Antibiotique - boîte de 12',     28.00, 15, 20),
 ('Ibuprofène 400 mg', 'Anti-inflammatoire - boîte de 20', 15.00, 50, 15),
 ('Spasfon',           'Antispasmodique - boîte de 30',    22.50,  5, 10),
 ('Vitamine C 500',    'Complément - tube de 20 comprimés',18.00, 60, 10);
