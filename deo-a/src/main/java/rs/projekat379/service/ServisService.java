package rs.projekat379.service;

import java.sql.Connection;
import java.sql.SQLException;
import rs.projekat379.config.Baza;
import rs.projekat379.dao.VoziloDao;
import rs.projekat379.exception.KonfliktException;
import rs.projekat379.exception.NijePronadjenoException;
import rs.projekat379.model.Vozilo;

public class ServisService {

    private final VoziloDao voziloDao = new VoziloDao();

    public void zavrsi(long voziloId) {
        try (Connection c = Baza.izvor().getConnection()) {
            c.setAutoCommit(false);
            try {
                Vozilo v = voziloDao.nadjiPoIdZakljucaj(c, voziloId)
                    .orElseThrow(() -> new NijePronadjenoException(
                        "Vozilo sa id " + voziloId + " ne postoji"));
                if (!"NA_SERVISU".equals(v.getStatus())) {
                    throw new KonfliktException("Vozilo nije na servisu");
                }
                voziloDao.zavrsiServis(c, voziloId);
                c.commit();
            } catch (RuntimeException | SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Greska pri radu sa bazom", e);
        }
    }
}