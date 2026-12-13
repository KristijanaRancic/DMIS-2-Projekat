package rs.projekat379.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import rs.projekat379.config.Baza;
import rs.projekat379.dao.VoziloDao;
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
}