CREATE DATABASE IF NOT EXISTS vozni_park_379 CHARACTER SET utf8mb4;
USE vozni_park_379;

DROP TABLE IF EXISTS servis;
DROP TABLE IF EXISTS rezervacija;
DROP TABLE IF EXISTS vozilo;
DROP TABLE IF EXISTS korisnik;

CREATE TABLE korisnik (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    korisnicko_ime  VARCHAR(50)  NOT NULL UNIQUE,
    ime_prezime     VARCHAR(100) NOT NULL
);

CREATE TABLE vozilo (
    id                     BIGINT AUTO_INCREMENT PRIMARY KEY,
    registracija           VARCHAR(20) NOT NULL UNIQUE,
    marka                  VARCHAR(50) NOT NULL,
    model                  VARCHAR(50) NOT NULL,
    kategorija             VARCHAR(20) NOT NULL,
    godina_proizvodnje     INT         NOT NULL,
    status                 VARCHAR(20) NOT NULL DEFAULT 'DOSTUPNO',
    kilometraza            INT         NOT NULL DEFAULT 0,
    km_poslednjeg_servisa  INT         NOT NULL DEFAULT 0,
    version                BIGINT      NOT NULL DEFAULT 0, 
    CONSTRAINT chk_vozilo_status CHECK (status IN ('DOSTUPNO', 'NA_SERVISU')),
    CONSTRAINT chk_vozilo_km CHECK (kilometraza >= km_poslednjeg_servisa)
);

CREATE TABLE rezervacija (
    id                        BIGINT AUTO_INCREMENT PRIMARY KEY,
    vozilo_id                 BIGINT      NOT NULL,
    korisnik_id               BIGINT      NOT NULL,
    termin_od                 DATETIME    NOT NULL,
    termin_do                 DATETIME    NOT NULL,
    status                    VARCHAR(20) NOT NULL DEFAULT 'AKTIVNA',
    kilometraza_pri_vracanju  INT         NULL,
    CONSTRAINT fk_rez_vozilo   FOREIGN KEY (vozilo_id)   REFERENCES vozilo (id),
    CONSTRAINT fk_rez_korisnik FOREIGN KEY (korisnik_id) REFERENCES korisnik (id),
    CONSTRAINT chk_rez_termin CHECK (termin_od < termin_do),
    CONSTRAINT chk_rez_status CHECK (status IN ('AKTIVNA', 'OTKAZANA', 'VRACENA')),
    INDEX idx_rez_vozilo_termin (vozilo_id, termin_od, termin_do)
);

CREATE TABLE servis (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    vozilo_id               BIGINT       NOT NULL,
    datum_pocetka           DATETIME     NOT NULL,
    kilometraza_pri_servisu INT          NOT NULL,
    napomena                VARCHAR(200) NULL,
    CONSTRAINT fk_servis_vozilo FOREIGN KEY (vozilo_id) REFERENCES vozilo (id)
);

INSERT INTO korisnik (korisnicko_ime, ime_prezime) VALUES
    ('petar.petrovic379',  'Petar Petrović'),
    ('marko.markovic379',  'Marko Marković'),
    ('veljko.veljkovic379', 'Veljko Veljković');

INSERT INTO vozilo (registracija, marka, model, kategorija, godina_proizvodnje, status, kilometraza, km_poslednjeg_servisa) VALUES
    ('KG-379-AB', 'Renault', 'Clio',    'MALI',    2020, 'DOSTUPNO', 13500, 0),
    ('KG-379-CD', 'Škoda',   'Octavia', 'SREDNJI', 2021, 'DOSTUPNO', 12000, 0),
    ('KG-379-EF', 'Fiat',    'Punto',   'MALI',    2016, 'DOSTUPNO',  2000, 0);
