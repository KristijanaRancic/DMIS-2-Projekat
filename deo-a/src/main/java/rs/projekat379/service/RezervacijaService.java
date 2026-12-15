package rs.projekat379.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import rs.projekat379.config.Baza;
import rs.projekat379.config.Pravila;
import rs.projekat379.dao.KorisnikDao;
import rs.projekat379.dao.RezervacijaDao;
import rs.projekat379.dao.ServisDao;
import rs.projekat379.dao.VoziloDao;
import rs.projekat379.dto.KilometrazaZahtev;
import rs.projekat379.dto.RezervacijaZahtev;
import rs.projekat379.exception.KonfliktException;
import rs.projekat379.exception.NevalidanZahtevException;
import rs.projekat379.exception.NijePronadjenoException;
import rs.projekat379.model.Rezervacija;
import rs.projekat379.model.Stranica;
import rs.projekat379.model.Vozilo;

public class RezervacijaService {
	

    private static final Set<String> STATUSI = Set.of("AKTIVNA", "OTKAZANA", "VRACENA");

    private final VoziloDao voziloDao = new VoziloDao();
    private final KorisnikDao korisnikDao = new KorisnikDao();
    private final RezervacijaDao rezervacijaDao = new RezervacijaDao();
    private final ServisDao servisDao = new ServisDao();

    public Rezervacija nadjiPoId(long id) {
        try (Connection c = Baza.izvor().getConnection()) {
            return rezervacijaDao.nadjiPoId(c, id)
                .orElseThrow(() -> nemaRezervacije(id));
        } catch (SQLException e) {
            throw new IllegalStateException("Greska pri radu sa bazom", e);
        }
    }

    public Rezervacija rezervisi(RezervacijaZahtev z) {
        validiraj(z);
        try (Connection c = Baza.izvor().getConnection()) {
            c.setAutoCommit(false);
            try {
                Rezervacija r = switch (Pravila.ZASTITA) {
                    case NEMA -> bezZastite(c, z);
                    case PESIMISTICKA -> pesimisticki(c, z);
                    case OPTIMISTICKA -> optimisticki(c, z);
                };
                c.commit();
                return r;
            } catch (RuntimeException | SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            if ("40001".equals(e.getSQLState())) {
                throw new KonfliktException("Istovremena izmena, pokusajte ponovo");
            }
            throw new IllegalStateException("Greska pri radu sa bazom", e);
        }
    }

    public Rezervacija otkazi(long id) {
        try (Connection c = Baza.izvor().getConnection()) {
            c.setAutoCommit(false);
            try {
                rezervacijaDao.nadjiPoId(c, id).orElseThrow(() -> nemaRezervacije(id));
                if (!rezervacijaDao.otkazi(c, id)) {
                    throw new KonfliktException("Rezervacija nije aktivna");
                }
                Rezervacija r = rezervacijaDao.nadjiPoId(c, id).orElseThrow();
                c.commit();
                return r;
            } catch (RuntimeException | SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Greska pri radu sa bazom", e);
        }
    }

    public Rezervacija vrati(long id, KilometrazaZahtev z) {
        if (z == null || z.getKilometraza() == null || z.getKilometraza() < 0) {
            throw new NevalidanZahtevException("kilometraza je obavezno polje i ne sme biti negativna");
        }
        int km = z.getKilometraza();
        try (Connection c = Baza.izvor().getConnection()) {
            c.setAutoCommit(false);
            try {
                Rezervacija r = rezervacijaDao.nadjiPoId(c, id).orElseThrow(() -> nemaRezervacije(id));
                if (!"AKTIVNA".equals(r.getStatus())) {
                    throw new KonfliktException("Rezervacija nije aktivna");
                }
                Vozilo v = voziloDao.nadjiPoIdZakljucaj(c, r.getVoziloId())
                    .orElseThrow(() -> nemaVozila(r.getVoziloId()));
                if (km < v.getKilometraza()) {
                    throw new NevalidanZahtevException("Kilometraza ne sme biti manja od trenutne ("
                        + v.getKilometraza() + ")");
                }
                if (!rezervacijaDao.vrati(c, id, km)) {
                    throw new KonfliktException("Rezervacija nije aktivna");
                }
                String status = v.getStatus();
                if ("DOSTUPNO".equals(status) && km - v.getKmPoslednjegServisa() >= Pravila.PRAG_SERVISA_KM) {
                    status = "NA_SERVISU";
                    servisDao.unesi(c, v.getId(), km, "Automatsko slanje na servis");
                }
                voziloDao.azuriraj(c, v.getId(), km, status);
                Rezervacija rez = rezervacijaDao.nadjiPoId(c, id).orElseThrow();
                c.commit();
                return rez;
            } catch (RuntimeException | SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Greska pri radu sa bazom", e);
        }
    }
    
    public Stranica<Rezervacija> lista(Long korisnikId, Long voziloId, String status, int page, int size) {
        if (page < 0) {
            throw new NevalidanZahtevException("page ne sme biti negativan");
        }
        if (size < 1 || size > 100) {
            throw new NevalidanZahtevException("size mora biti izmedju 1 i 100");
        }
        if (status != null && !STATUSI.contains(status)) {
            throw new NevalidanZahtevException(
                "Nepoznat status: " + status + " (dozvoljeno: AKTIVNA, OTKAZANA, VRACENA)");
        }
        try (Connection c = Baza.izvor().getConnection()) {
            List<Rezervacija> sadrzaj = rezervacijaDao.lista(c, korisnikId, voziloId, status, page, size);
            long ukupno = rezervacijaDao.broji(c, korisnikId, voziloId, status);
            return new Stranica<>(sadrzaj, page, size, ukupno);
        } catch (SQLException e) {
            throw new IllegalStateException("Greska pri radu sa bazom", e);
        }
    }

    private Rezervacija bezZastite(Connection c, RezervacijaZahtev z) throws SQLException {
        Vozilo v = voziloDao.nadjiPoId(c, z.getVoziloId())
            .orElseThrow(() -> nemaVozila(z.getVoziloId()));
        if (!korisnikDao.postoji(c, z.getKorisnikId())) {
            throw nemaKorisnika(z.getKorisnikId());
        }
        return proveriIUpisi(c, v, z);
    }

    private Rezervacija pesimisticki(Connection c, RezervacijaZahtev z) throws SQLException {
        Vozilo v = voziloDao.nadjiPoIdZakljucaj(c, z.getVoziloId())
            .orElseThrow(() -> nemaVozila(z.getVoziloId()));
        if (!korisnikDao.zakljucaj(c, z.getKorisnikId())) {
            throw nemaKorisnika(z.getKorisnikId());
        }
        return proveriIUpisi(c, v, z);
    }

    private Rezervacija optimisticki(Connection c, RezervacijaZahtev z) throws SQLException {
        Vozilo v = voziloDao.nadjiPoId(c, z.getVoziloId())
            .orElseThrow(() -> nemaVozila(z.getVoziloId()));
        if (!korisnikDao.postoji(c, z.getKorisnikId())) {
            throw nemaKorisnika(z.getKorisnikId());
        }
        if (!voziloDao.povecajVerziju(c, v.getId(), v.getVersion())) {
            throw new KonfliktException("Vozilo je u medjuvremenu izmenjeno (konflikt verzije)");
        }
        return proveriIUpisi(c, v, z);
    }

    private Rezervacija proveriIUpisi(Connection c, Vozilo v, RezervacijaZahtev z) throws SQLException {
        if (!"DOSTUPNO".equals(v.getStatus())) {
            throw new KonfliktException("Vozilo nije dostupno (status: " + v.getStatus() + ")");
        }
        if (rezervacijaDao.brojAktivnih(c, z.getKorisnikId()) >= Pravila.MAX_AKTIVNIH_REZERVACIJA) {
            throw new KonfliktException("Korisnik vec ima " + Pravila.MAX_AKTIVNIH_REZERVACIJA
                + " aktivne rezervacije");
        }
        if (rezervacijaDao.brojPreklapanja(c, v.getId(), z.getTerminOd(), z.getTerminDo()) > 0) {
            throw new KonfliktException("Vozilo je vec rezervisano u trazenom terminu");
        }

        pauza();

        Rezervacija r = new Rezervacija();
        r.setVoziloId(v.getId());
        r.setKorisnikId(z.getKorisnikId());
        r.setTerminOd(z.getTerminOd());
        r.setTerminDo(z.getTerminDo());
        long id = rezervacijaDao.unesi(c, r);
        return rezervacijaDao.nadjiPoId(c, id).orElseThrow();
    }

    private void pauza() {
        if (Pravila.PAUZA_MS > 0) {
            try {
                Thread.sleep(Pravila.PAUZA_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void validiraj(RezervacijaZahtev z) {
        if (z == null) {
            throw new NevalidanZahtevException("Telo zahteva je prazno");
        }
        if (z.getVoziloId() == null) {
            throw new NevalidanZahtevException("voziloId je obavezno polje");
        }
        if (z.getKorisnikId() == null) {
            throw new NevalidanZahtevException("korisnikId je obavezno polje");
        }
        LocalDateTime od = z.getTerminOd();
        LocalDateTime doo = z.getTerminDo();
        if (od == null || doo == null) {
            throw new NevalidanZahtevException("terminOd i terminDo su obavezna polja");
        }
        if (!od.isBefore(doo)) {
            throw new NevalidanZahtevException("terminOd mora biti pre terminDo");
        }
        if (od.isBefore(LocalDateTime.now())) {
            throw new NevalidanZahtevException("Termin ne sme poceti u proslosti");
        }
        if (Duration.between(od, doo).compareTo(Duration.ofDays(Pravila.NAJDUZI_TERMIN_DANA)) > 0) {
            throw new NevalidanZahtevException("Termin moze trajati najvise "
                + Pravila.NAJDUZI_TERMIN_DANA + " dana");
        }
    }

    private NijePronadjenoException nemaRezervacije(long id) {
        return new NijePronadjenoException("Rezervacija sa id " + id + " ne postoji");
    }

    private NijePronadjenoException nemaVozila(long id) {
        return new NijePronadjenoException("Vozilo sa id " + id + " ne postoji");
    }

    private NijePronadjenoException nemaKorisnika(long id) {
        return new NijePronadjenoException("Korisnik sa id " + id + " ne postoji");
    }
}