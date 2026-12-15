package rs.projekat379.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import rs.projekat379.model.Vozilo;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class VoziloRepositoryTest {

    @Autowired
    VoziloRepository repo;

    @BeforeEach
    void priprema() {
        repo.save(vozilo("TEST-379-01", "MALI", "DOSTUPNO", 15000, 0));
        repo.save(vozilo("TEST-379-02", "MALI", "NA_SERVISU", 20000, 0));
        repo.save(vozilo("TEST-379-03", "SREDNJI", "DOSTUPNO", 3000, 0));
        repo.save(vozilo("TEST-379-04", "SREDNJI", "DOSTUPNO", 9000, 5000));
    }

    @Test
    void filterPoStatusuIKategoriji() {
        Specification<Vozilo> filter = VoziloSpecifikacije.imaStatus("DOSTUPNO")
                .and(VoziloSpecifikacije.imaKategoriju("MALI"));

        List<Vozilo> rezultat = repo.findAll(filter);

        assertThat(rezultat).extracting(Vozilo::getRegistracija).containsExactly("TEST-379-01");
    }

    @Test
    void filterBezUslovaVracaSve() {
        Specification<Vozilo> filter = VoziloSpecifikacije.imaStatus(null)
                .and(VoziloSpecifikacije.imaKategoriju(null));

        assertThat(repo.findAll(filter)).hasSize(4);
    }

    @Test
    void straniceVracajuTrazenuStranu() {
        Page<Vozilo> strana = repo.findAll(VoziloSpecifikacije.imaStatus(null), PageRequest.of(1, 3, Sort.by("id")));

        assertThat(strana.getTotalElements()).isEqualTo(4);
        assertThat(strana.getTotalPages()).isEqualTo(2);
        assertThat(strana.getContent()).hasSize(1);
    }

    @Test
    void jpqlUpitNalaziVozilaIznadPragaServisa() {
        // prag za indeks 379 je 14.000 km, a vozilo 4 ima 9000 - 5000 = 4000 km od servisa
        List<Vozilo> zaServis = repo.zaServis(14_000);

        assertThat(zaServis).extracting(Vozilo::getRegistracija).containsExactly("TEST-379-01");
    }

    @Test
    void izvedeniUpitProveravaRegistraciju() {
        assertThat(repo.existsByRegistracija("TEST-379-01")).isTrue();
        assertThat(repo.existsByRegistracija("NE-POSTOJI")).isFalse();
    }

    @Test
    void verzijaSeUvecavaPriIzmeni() {
        Vozilo v = repo.saveAndFlush(vozilo("TEST-379-05", "MALI", "DOSTUPNO", 100, 0));
        long pocetna = v.getVersion();

        v.setKilometraza(200);
        Vozilo izmenjeno = repo.saveAndFlush(v);

        assertThat(izmenjeno.getVersion()).isEqualTo(pocetna + 1);
    }

    private static Vozilo vozilo(String registracija, String kategorija, String status, int km, int kmServis) {
        Vozilo v = new Vozilo();
        v.setRegistracija(registracija);
        v.setMarka("Test");
        v.setModel("379");
        v.setKategorija(kategorija);
        v.setGodinaProizvodnje(2020);
        v.setStatus(status);
        v.setKilometraza(km);
        v.setKmPoslednjegServisa(kmServis);
        return v;
    }
}
