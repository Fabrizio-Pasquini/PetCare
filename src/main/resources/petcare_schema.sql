CREATE DATABASE IF NOT EXISTS petcare
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE petcare;

-- Pulizia in ordine inverso rispetto alle Foreign Key
DROP TABLE IF EXISTS notifiche;
DROP TABLE IF EXISTS attivita_diario;
DROP TABLE IF EXISTS prenotazioni;
DROP TABLE IF EXISTS struttura_animali;
DROP TABLE IF EXISTS struttura_servizi;
DROP TABLE IF EXISTS strutture;
DROP TABLE IF EXISTS animali;
DROP TABLE IF EXISTS utenti;

-- ==========================================
-- 1. TABELLA UTENTI (Proprietari e Gestori)
-- ==========================================
CREATE TABLE utenti (
    email VARCHAR(100) PRIMARY KEY,
    password VARCHAR(100) NOT NULL,
    nome VARCHAR(100) NOT NULL,
    cognome VARCHAR(100) NOT NULL,
    telefono VARCHAR(30) NOT NULL,
    via VARCHAR(150) NOT NULL,
    citta VARCHAR(100) NOT NULL,
    partita_iva VARCHAR(20),
    tipo VARCHAR(30) NOT NULL
);

-- ==========================================
-- 2. TABELLA ANIMALI
-- ==========================================
CREATE TABLE animali (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    tipo_animale VARCHAR(30) NOT NULL,
    razza VARCHAR(100) NOT NULL,
    sesso VARCHAR(20) NOT NULL,
    data_nascita DATE NOT NULL,
    peso DOUBLE NOT NULL,
    microchip VARCHAR(50),
    percorso_libretto_pdf VARCHAR(255),
    proprietario_email VARCHAR(100) NOT NULL,
    FOREIGN KEY (proprietario_email) REFERENCES utenti(email) ON DELETE CASCADE
);

-- ==========================================
-- 3. TABELLA STRUTTURE + TABELLE PONTE (1NF)
-- ==========================================
CREATE TABLE strutture (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    via VARCHAR(150) NOT NULL,
    citta VARCHAR(100) NOT NULL,
    posti_totali INT NOT NULL,
    tariffa_giornaliera DOUBLE NOT NULL,
    gestore_email VARCHAR(100) NOT NULL,
    FOREIGN KEY (gestore_email) REFERENCES utenti(email) ON DELETE CASCADE
);

CREATE TABLE struttura_servizi (
    struttura_id INT NOT NULL,
    servizio VARCHAR(50) NOT NULL,
    PRIMARY KEY (struttura_id, servizio),
    FOREIGN KEY (struttura_id) REFERENCES strutture(id) ON DELETE CASCADE
);

CREATE TABLE struttura_animali (
    struttura_id INT NOT NULL,
    tipo_animale VARCHAR(50) NOT NULL,
    PRIMARY KEY (struttura_id, tipo_animale),
    FOREIGN KEY (struttura_id) REFERENCES strutture(id) ON DELETE CASCADE
);

-- ==========================================
-- 4. TABELLA PRENOTAZIONI E DIARIO
-- ==========================================
CREATE TABLE prenotazioni (
    id INT AUTO_INCREMENT PRIMARY KEY,
    proprietario_email VARCHAR(100) NOT NULL,
    animale_id INT NOT NULL,
    struttura_id INT NOT NULL,
    servizio VARCHAR(50) NOT NULL,
    data_inizio DATE NOT NULL,
    data_fine DATE NOT NULL,
    stato VARCHAR(30) NOT NULL,
    motivo_rifiuto TEXT,
    FOREIGN KEY (proprietario_email) REFERENCES utenti(email) ON DELETE CASCADE,
    FOREIGN KEY (animale_id) REFERENCES animali(id) ON DELETE CASCADE,
    FOREIGN KEY (struttura_id) REFERENCES strutture(id) ON DELETE CASCADE
);

CREATE TABLE attivita_diario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    prenotazione_id INT NOT NULL,
    data DATE NOT NULL,
    ora TIME NOT NULL,
    titolo VARCHAR(150) NOT NULL,
    descrizione TEXT,
    FOREIGN KEY (prenotazione_id) REFERENCES prenotazioni(id) ON DELETE CASCADE
);

-- ==========================================
-- 5. TABELLA NOTIFICHE
-- ==========================================
CREATE TABLE notifiche (
    id INT AUTO_INCREMENT PRIMARY KEY,
    destinatario_email VARCHAR(100) NOT NULL,
    messaggio TEXT NOT NULL,
    data_ora DATETIME NOT NULL,
    letta BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (destinatario_email) REFERENCES utenti(email) ON DELETE CASCADE
);

-- ==========================================
-- DATI DEMO INIZIALI (identici a Memory/CSV)
-- ==========================================

INSERT INTO utenti (email, password, nome, cognome, telefono, via, citta, partita_iva, tipo) VALUES
('proprietario1@petcare.it', 'MarioRossi123', 'Mario', 'Rossi', '3331112222', 'Via Roma 10', 'Roma', NULL, 'PROPRIETARIO'),
('proprietario2@petcare.it', 'GiuliaBianchi123', 'Giulia', 'Bianchi', '3332223333', 'Via Milano 25', 'Roma', NULL, 'PROPRIETARIO'),
('gestore1@petcare.it', 'Gestore123', 'Luca', 'Verdi', '3334445555', 'Via Appia 50', 'Roma', '12345678901', 'GESTORE_STRUTTURA'),
('gestore2@petcare.it', 'SaraNeri123', 'Sara', 'Neri', '3336667777', 'Via Tuscolana 88', 'Roma', '98765432109', 'GESTORE_STRUTTURA');

INSERT INTO animali (id, nome, tipo_animale, razza, sesso, data_nascita, peso, microchip, percorso_libretto_pdf, proprietario_email) VALUES
(1, 'Fido', 'CANE', 'Labrador Retriever', 'Maschio', '2021-05-14', 28.5, '380260000123456', 'libretti/fido_libretto.pdf', 'proprietario1@petcare.it'),
(2, 'Micio', 'GATTO', 'Europeo', 'Maschio', '2022-09-03', 4.2, '', 'libretti/micio_libretto.pdf', 'proprietario1@petcare.it'),
(3, 'Luna', 'CANE', 'Border Collie', 'Femmina', '2020-11-20', 18.0, '380260000654321', 'libretti/luna_libretto.pdf', 'proprietario2@petcare.it'),
(4, 'Neve', 'CONIGLIO', 'Ariete Nano', 'Femmina', '2023-03-10', 1.6, NULL, 'libretti/neve_libretto.pdf', 'proprietario2@petcare.it');

INSERT INTO strutture (id, nome, via, citta, posti_totali, tariffa_giornaliera, gestore_email) VALUES
(1, 'Pet Resort Villa Borghese', 'Via Veneto 88', 'Roma', 10, 40.0, 'gestore2@petcare.it'),
(2, 'Oasi degli Animali', 'Via Appia Nuova 710', 'Roma', 20, 20.0, 'gestore1@petcare.it'),
(3, 'Clinica e Pensione San Francesco', 'Via Salaria 112', 'Monterotondo', 8, 30.0, 'gestore1@petcare.it'),
(4, 'Clinica e Pensione San Marco', 'Via Roma 58', 'Rieti', 8, 30.0, 'gestore1@petcare.it');

-- Nota: se nell'enum TipoServizio hai anche altri valori oltre a questi tre, aggiungili sulla riga (1, '...')
INSERT INTO struttura_servizi (struttura_id, servizio) VALUES
(1, 'PENSIONE'), (1, 'VISITA_VETERINARIA'), (1, 'FISIOTERAPIA'),
(2, 'PENSIONE'),
(3, 'VISITA_VETERINARIA'), (3, 'PENSIONE'), (3, 'FISIOTERAPIA'),
(4, 'VISITA_VETERINARIA'), (4, 'PENSIONE'), (4, 'FISIOTERAPIA');

INSERT INTO struttura_animali (struttura_id, tipo_animale) VALUES
(1, 'CANE'), (1, 'GATTO'), (1, 'CONIGLIO'),
(2, 'GATTO'), (2, 'CONIGLIO'),
(3, 'CANE'),
(4, 'CANE');