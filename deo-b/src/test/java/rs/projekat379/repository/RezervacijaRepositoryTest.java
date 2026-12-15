package rs.projekat379.repository;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.time.LocalDateTime;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import rs.projekat379.model.Korisnik;
import rs.projekat379.model.Rezervacija;
import rs.projekat379.model.Vozilo;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RezervacijaRepositoryTest {

    private static final LocalDateTime OD = LocalDateTime.of(2027, 8, 1, 8, 0);
    private static final LocalDateTime DO = LocalDateTime.of(2027, 8, 3, 8, 0);

    @Autowired
    RezervacijaRepository rezervacije;
    @Autowired
    VoziloRepository vozila;
    @Autowired
    KorisnikRepository korisnici;
    @Autowired
    EntityManager em;
    @Autowired
    EntityManagerFactory emf;

    Vozilo vozilo;
    Korisnik korisnik;

    @BeforeEach
    void priprema() {
        vozilo = new Vozilo();
        vozilo.setRegistracija("TEST-379-R1");
        vozilo.setMarka("Test");
        vozilo.setModel("379");
        vozilo.setKategorija("MALI");
        vozilo.setGodinaProizvodnje(2020);
        vozilo.setStatus("DOSTUPNO");
        vozilo = vozila.save(vozilo);

        korisnik = new Korisnik();
        korisnik.setKorisnickoIme("test379.rezervacije");
        korisnik.setImePrezime("Test Korisnik 379");
        korisnik = korisnici.save(korisnik);
    }

    @Test
    void brojPreklapanjaPrepoznajeTerminKojiSePreklapa() {
        sacuvaj("AKTIVNA", OD, DO);

        assertThat(rezervacije.brojPreklapanja(vozilo.getId(), OD.plusDays(1), DO.plusDays(1))).isEqualTo(1);
    }

    @Test
    void terminKojiPocinjeKadaDrugiZavrsavaNijePreklapanje() {
        sacuvaj("AKTIVNA", OD, DO);

        assertThat(rezervacije.brojPreklapanja(vozilo.getId(), DO, DO.plusDays(2))).isZero();
    }

    @Test
    void otkazanaRezervacijaNeBlokiraTermin() {
        sacuvaj("OTKAZANA", OD, DO);

        assertThat(rezervacije.brojPreklapanja(vozilo.getId(), OD, DO)).isZero();
    }

    @Test
    void brojiSamoAktivneRezervacijeKorisnika() {
        sacuvaj("AKTIVNA", OD, DO);
        sacuvaj("OTKAZANA", OD.plusDays(10), DO.plusDays(10));
        sacuvaj("VRACENA", OD.plusDays(20), DO.plusDays(20));

        assertThat(rezervacije.countByKorisnikIdAndStatus(korisnik.getId(), "AKTIVNA")).isEqualTo(1);
    }

    @Test
    void listaSaFilteromNemaN1Problem() {
        for (int i = 0; i < 5; i++) {
            Vozilo v = new Vozilo();
            v.setRegistracija("TEST-379-N" + i);
            v.setMarka("Test");
            v.setModel("379");
            v.setKategorija("MALI");
            v.setGodinaProizvodnje(2020);
            v.setStatus("DOSTUPNO");
            v = vozila.save(v);
            Korisnik k = new Korisnik();
            k.setKorisnickoIme("test379.n" + i);
            k.setImePrezime("Test " + i);
            k = korisnici.save(k);
            Rezervacija r = new Rezervacija();
            r.setVozilo(v);
            r.setKorisnik(k);
            r.setTerminOd(OD.plusDays(i * 10L));
            r.setTerminDo(DO.plusDays(i * 10L));
            r.setStatus("AKTIVNA");
            rezervacije.save(r);
        }
        em.flush();
        em.clear();

        Statistics stat = emf.unwrap(SessionFactory.class).getStatistics();
        stat.clear();

        Page<Rezervacija> strana = rezervacije.findAll(
                RezervacijaSpecifikacije.imaStatus("AKTIVNA"),
                PageRequest.of(0, 10, Sort.by("id")));
        // dodir lenjih veza, kao sto radi RezervacijaDto.iz
        strana.getContent().forEach(r -> {
            r.getVozilo().getRegistracija();
            r.getKorisnik().getImePrezime();
        });

        assertThat(strana.getContent()).hasSize(5);
        // jedan select sa JOIN-om (+ eventualni count), bez po jednog upita za svaku rezervaciju
        assertThat(stat.getPrepareStatementCount()).isLessThanOrEqualTo(2);
    }

    private void sacuvaj(String status, LocalDateTime od, LocalDateTime doo) {
        Rezervacija r = new Rezervacija();
        r.setVozilo(vozilo);
        r.setKorisnik(korisnik);
        r.setTerminOd(od);
        r.setTerminDo(doo);
        r.setStatus(status);
        rezervacije.saveAndFlush(r);
    }
}
