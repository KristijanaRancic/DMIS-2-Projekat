package rs.projekat379.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import rs.projekat379.config.Baza;
import rs.projekat379.dao.VoziloDao;
import rs.projekat379.exception.NijePronadjenoException;
import rs.projekat379.model.Stranica;
import rs.projekat379.model.Vozilo;

public class VoziloService {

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
        try (Connection c = Baza.izvor().getConnection()) {
            List<Vozilo> vozila = dao.lista(c, status, kategorija, page, size);
            long ukupno = dao.broji(c, status, kategorija);
            return new Stranica<>(vozila, page, size, ukupno);
        } catch (SQLException e) {
            throw new IllegalStateException("Greska pri radu sa bazom", e);
        }
    }
}