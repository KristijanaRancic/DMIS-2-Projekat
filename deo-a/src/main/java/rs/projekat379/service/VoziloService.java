package rs.projekat379.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.Year;
import java.util.List;
import java.util.Set;
import rs.projekat379.config.Baza;
import rs.projekat379.config.Pravila;
import rs.projekat379.dao.VoziloDao;
import rs.projekat379.dto.VoziloZahtev;
import rs.projekat379.exception.KonfliktException;
import rs.projekat379.exception.NevalidanZahtevException;
import rs.projekat379.exception.NijePronadjenoException;
import rs.projekat379.model.Stranica;
import rs.projekat379.model.Vozilo;

public class VoziloService {

    private static final Set<String> STATUSI = Set.of("DOSTUPNO", "NA_SERVISU");

    private final VoziloDao dao = new VoziloDao();

    public Vozilo nadjiPoId(long id) {
        try (Connection c = Baza.izvor().getConnection()) {
            return dao.nadjiPoId(c, id)
                .orElseThrow(() -> new NijePronadjenoException(
                    "Vozilo sa id " + id + " ne postoji"));
        } catch (SQLException e) {
            throw new IllegalStateException("Greska pri radu sa bazom", e);
        }
    }

    public Stranica<Vozilo> lista(String status, String kategorija, int page, int size) {
        if (page < 0) {
            throw new NevalidanZahtevException("page ne sme biti negativan");
        }
        if (size < 1 || size > 100) {
            throw new NevalidanZahtevException("size mora biti izmedju 1 i 100");
        }
        if (status != null && !STATUSI.contains(status)) {
            throw new NevalidanZahtevException(
                "Nepoznat status: " + status + " (dozvoljeno: DOSTUPNO, NA_SERVISU)");
        }
        try (Connection c = Baza.izvor().getConnection()) {
            List<Vozilo> vozila = dao.lista(c, status, kategorija, page, size);
            long ukupno = dao.broji(c, status, kategorija);
            return new Stranica<>(vozila, page, size, ukupno);
        } catch (SQLException e) {
            throw new IllegalStateException("Greska pri radu sa bazom", e);
        }
    }

    public Vozilo dodaj(VoziloZahtev z) {
        validiraj(z);

        Vozilo novo = new Vozilo();
        novo.setRegistracija(z.getRegistracija().trim().toUpperCase());
        novo.setMarka(z.getMarka().trim());
        novo.setModel(z.getModel().trim());
        novo.setKategorija(z.getKategorija().trim().toUpperCase());
        novo.setGodinaProizvodnje(z.getGodinaProizvodnje());
        novo.setStatus("DOSTUPNO");
        int km = z.getKilometraza() == null ? 0 : z.getKilometraza();
        novo.setKilometraza(km);
        novo.setKmPoslednjegServisa(km);

        try (Connection c = Baza.izvor().getConnection()) {
            c.setAutoCommit(false);
            try {
                if (dao.broji(c, null, null) >= Pravila.KAPACITET_VOZILA) {
                    throw new KonfliktException("Vozni park je pun (najvise "
                        + Pravila.KAPACITET_VOZILA + " vozila)");
                }
                if (dao.postojiRegistracija(c, novo.getRegistracija())) {
                    throw new KonfliktException("Vozilo sa registracijom "
                        + novo.getRegistracija() + " vec postoji");
                }
                long id = dao.unesi(c, novo);
                Vozilo sacuvano = dao.nadjiPoId(c, id).orElseThrow();
                c.commit();
                return sacuvano;
            } catch (RuntimeException | SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Greska pri radu sa bazom", e);
        }
    }

    public Vozilo izmeni(long id, VoziloZahtev z) {
        validiraj(z);
        String registracija = z.getRegistracija().trim().toUpperCase();
        try (Connection c = Baza.izvor().getConnection()) {
            c.setAutoCommit(false);
            try {
                Vozilo v = dao.nadjiPoIdZakljucaj(c, id)
                    .orElseThrow(() -> new NijePronadjenoException(
                        "Vozilo sa id " + id + " ne postoji"));
                if (dao.postojiRegistracijaOsimVozila(c, registracija, id)) {
                    throw new KonfliktException("Vozilo sa registracijom " + registracija + " vec postoji");
                }
                v.setRegistracija(registracija);
                v.setMarka(z.getMarka().trim());
                v.setModel(z.getModel().trim());
                v.setKategorija(z.getKategorija().trim().toUpperCase());
                v.setGodinaProizvodnje(z.getGodinaProizvodnje());
                dao.azurirajPodatke(c, v);
                Vozilo sacuvano = dao.nadjiPoId(c, id).orElseThrow();
                c.commit();
                return sacuvano;
            } catch (RuntimeException | SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Greska pri radu sa bazom", e);
        }
    }

    public void obrisi(long id) {
        try (Connection c = Baza.izvor().getConnection()) {
            c.setAutoCommit(false);
            try {
                dao.nadjiPoIdZakljucaj(c, id)
                    .orElseThrow(() -> new NijePronadjenoException(
                        "Vozilo sa id " + id + " ne postoji"));
                dao.obrisi(c, id);
                c.commit();
            } catch (RuntimeException | SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new KonfliktException("Vozilo ima rezervacije ili servise i ne moze se obrisati");
        } catch (SQLException e) {
            throw new IllegalStateException("Greska pri radu sa bazom", e);
        }
    }

    private void validiraj(VoziloZahtev z) {
        if (z == null) {
            throw new NevalidanZahtevException("Telo zahteva je prazno");
        }
        tekst(z.getRegistracija(), "registracija", 20);
        tekst(z.getMarka(), "marka", 50);
        tekst(z.getModel(), "model", 50);
        tekst(z.getKategorija(), "kategorija", 20);
        int najvisa = Year.now().getValue() + 1;
        Integer godina = z.getGodinaProizvodnje();
        if (godina == null || godina < 1990 || godina > najvisa) {
            throw new NevalidanZahtevException(
                "godinaProizvodnje mora biti izmedju 1990 i " + najvisa);
        }
        if (z.getKilometraza() != null && z.getKilometraza() < 0) {
            throw new NevalidanZahtevException("kilometraza ne sme biti negativna");
        }
    }

    private void tekst(String vrednost, String naziv, int maks) {
        if (vrednost == null || vrednost.isBlank()) {
            throw new NevalidanZahtevException(naziv + " je obavezno polje");
        }
        if (vrednost.trim().length() > maks) {
            throw new NevalidanZahtevException(
                naziv + " moze imati najvise " + maks + " znakova");
        }
    }
}