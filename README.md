# DMIS Projekat 2 - Vozni park (indeks 379)

## Pokretanje Dela A

1. U MySQL-u (phpMyAdmin - Import) uvezi sql/sema.sql.
2. Kopiraj deo-a/src/main/resources/db.properties.example u db.properties i upisi korisnika i lozinku baze.
3. Pokreni klasu rs.projekat379.Pokretac. Server radi na http://localhost:8080/api
4. Varijanta zastite se bira VM argumentom: -Dzastita=NEMA | PESIMISTICKA | OPTIMISTICKA (podrazumevano PESIMISTICKA).
   Pauza za test: -Dpauza.ms=50

## Test konkurentnosti

1. Pokreni server sa zeljenom varijantom zastite.
2. Pokreni klasu rs.projekat379.klijent.KlijentOpterecenja.
3. Log se snima u deo-a/logovi.

## Postman

Kolekcija: Postman/Vozni park 379.postman_collection.json. Pre pokretanja uvezi sql/sema.sql, pa pokreni kolekciju preko Collection Runner-a.