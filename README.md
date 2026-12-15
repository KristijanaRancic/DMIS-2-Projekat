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


## Pokretanje Dela B (Spring Boot + JPA)

1. Baza mora biti ista kao za Deo A: uvezi `sql/sema.sql` u MySQL (phpMyAdmin - Import).
2. U `deo-b/src/main/resources/application.properties` proveri korisnika i lozinku baze.
3. Zaustavi Deo A ako radi, jer oba dela koriste port 8080.
4. Pokreni klasu `rs.projekat379.VozniParkApplication`. Server radi na http://localhost:8080/api
5. Varijanta zastite se bira VM argumentom: `-Dzastita=PESIMISTICKA` ili `-Dzastita=OPTIMISTICKA` (podrazumevano PESIMISTICKA).
   Pauza za test: `-Dpauza.ms=50`
6. Swagger UI: http://localhost:8080/api/swagger-ui.html

Deo B koristi `ddl-auto=validate` i `open-in-view=false`, a Hibernate SQL upiti se ispisuju u konzoli.

## Testovi Dela B

Testovi su u `deo-b/src/test` (@DataJpaTest, @WebMvcTest i integracioni testovi konkurentnosti) i rade nad H2 bazom u memoriji, pa ne diraju MySQL.
Pokretanje: desni klik na `src/test/java` - Run As - JUnit Test, ili `mvn test` u folderu `deo-b`.

## Test konkurentnosti nad Delom B

1. Pokreni Deo B sa zeljenom varijantom zastite (korak 5 iznad).
2. Pokreni klasu `rs.projekat379.klijent.KlijentOpterecenja` iz projekta `deo-a` sa argumentom `B` (Run Configurations - Arguments - Program arguments).
3. Klijent upisuje log u folder `logovi` projekta `deo-a`. Logovi svih varijanti se cuvaju u folderu `logovi` u korenu repozitorijuma.