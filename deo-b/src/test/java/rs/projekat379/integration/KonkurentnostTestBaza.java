package rs.projekat379.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import rs.projekat379.dto.RezervacijaZahtev;
import rs.projekat379.exception.KonfliktException;
import rs.projekat379.model.Korisnik;
import rs.projekat379.model.Vozilo;
import rs.projekat379.repository.KorisnikRepository;
import rs.projekat379.repository.VoziloRepository;
import rs.projekat379.service.RezervacijaService;

/** Zajednicka logika: 50 istovremenih rezervacija istog vozila u istom terminu. */
abstract class KonkurentnostTestBaza {

    static final int BROJ_ZAHTEVA = 50;

    @Autowired
    RezervacijaService servis;
    @Autowired
    VoziloRepository vozila;
    @Autowired
    KorisnikRepository korisnici;
    @Autowired
    JdbcTemplate jdbc;

    Long voziloId;
    final List<Long> korisniciIds = new ArrayList<>();

    @BeforeEach
    void priprema() {
        ocisti();

        Vozilo v = new Vozilo();
        v.setRegistracija("IT-379-01");
        v.setMarka("Test");
        v.setModel("379");
        v.setKategorija("MALI");
        v.setGodinaProizvodnje(2020);
        v.setStatus("DOSTUPNO");
        voziloId = vozila.save(v).getId();

        for (int i = 1; i <= BROJ_ZAHTEVA; i++) {
            Korisnik k = new Korisnik();
            k.setKorisnickoIme(String.format("test379.it%02d", i));
            k.setImePrezime("Test Korisnik " + i);
            korisniciIds.add(korisnici.save(k).getId());
        }
    }

    @AfterEach
    void ocisti() {
        jdbc.update("DELETE FROM rezervacija");
        jdbc.update("DELETE FROM servis");
        jdbc.update("DELETE FROM vozilo");
        jdbc.update("DELETE FROM korisnik");
        korisniciIds.clear();
    }

    @Test
    void odPedesetIstovremenihZahtevaUspevaTacnoJedan() throws Exception {
        LocalDateTime od = LocalDateTime.now().plusDays(30).withNano(0);
        LocalDateTime doo = od.plusDays(2);

        ExecutorService pool = Executors.newFixedThreadPool(BROJ_ZAHTEVA);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger uspesni = new AtomicInteger();
        AtomicInteger odbijeni = new AtomicInteger();
        AtomicInteger ostalo = new AtomicInteger();
        List<String> neocekivane = java.util.Collections.synchronizedList(new ArrayList<>());
        List<Future<?>> zadaci = new ArrayList<>();

        for (Long korisnikId : korisniciIds) {
            zadaci.add(pool.submit(() -> {
                start.await();
                try {
                    servis.rezervisi(new RezervacijaZahtev(voziloId, korisnikId, od, doo));
                    uspesni.incrementAndGet();
                } catch (KonfliktException | org.springframework.dao.ConcurrencyFailureException e) {
                    odbijeni.incrementAndGet();
                } catch (Exception e) {
                    ostalo.incrementAndGet();
                    neocekivane.add(e.getClass().getName() + ": " + e.getMessage());
                }
                return null;
            }));
        }
        start.countDown();
        for (Future<?> f : zadaci) {
            f.get();
        }
        pool.shutdown();

        Integer aktivnih = jdbc.queryForObject(
                "SELECT COUNT(*) FROM rezervacija WHERE vozilo_id = ? AND status = 'AKTIVNA'",
                Integer.class, voziloId);

        assertThat(ostalo.get()).as("neocekivane greske: " + neocekivane).isZero();
        assertThat(uspesni.get()).as("uspesnih").isEqualTo(1);
        assertThat(odbijeni.get()).as("odbijenih (409)").isEqualTo(BROJ_ZAHTEVA - 1);
        assertThat(aktivnih).as("aktivnih rezervacija u bazi").isEqualTo(1);
    }
}
