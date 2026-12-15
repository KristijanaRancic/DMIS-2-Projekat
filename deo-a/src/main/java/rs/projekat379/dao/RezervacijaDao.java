package rs.projekat379.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import rs.projekat379.model.Rezervacija;

public class RezervacijaDao {

    private static final String KOLONE =
        "id, vozilo_id, korisnik_id, termin_od, termin_do, status, kilometraza_pri_vracanju";

    public long brojPreklapanja(Connection c, long voziloId,
                                LocalDateTime terminOd, LocalDateTime terminDo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM rezervacija "
                + "WHERE vozilo_id = ? AND status = 'AKTIVNA' "
                + "AND termin_od < ? AND termin_do > ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, voziloId);
            ps.setObject(2, terminDo);
            ps.setObject(3, terminOd);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public long brojAktivnih(Connection c, long korisnikId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM rezervacija WHERE korisnik_id = ? AND status = 'AKTIVNA'";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, korisnikId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public long unesi(Connection c, Rezervacija r) throws SQLException {
        String sql = "INSERT INTO rezervacija (vozilo_id, korisnik_id, termin_od, termin_do, status) "
                + "VALUES (?, ?, ?, ?, 'AKTIVNA')";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, r.getVoziloId());
            ps.setLong(2, r.getKorisnikId());
            ps.setObject(3, r.getTerminOd());
            ps.setObject(4, r.getTerminDo());
            ps.executeUpdate();
            try (ResultSet kljucevi = ps.getGeneratedKeys()) {
                kljucevi.next();
                return kljucevi.getLong(1);
            }
        }
    }

    public Optional<Rezervacija> nadjiPoId(Connection c, long id) throws SQLException {
        String sql = "SELECT " + KOLONE + " FROM rezervacija WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(izReda(rs));
                }
                return Optional.empty();
            }
        }
    }

    public List<Rezervacija> lista(Connection c, Long korisnikId, Long voziloId, String status,
                                   int page, int size) throws SQLException {
        List<Object> parametri = new ArrayList<>();
        String uslov = napraviUslov(korisnikId, voziloId, status, parametri);
        String sql = "SELECT " + KOLONE + " FROM rezervacija" + uslov + " ORDER BY id LIMIT ? OFFSET ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            int i = postaviParametre(ps, parametri);
            ps.setInt(i++, size);
            ps.setInt(i, page * size);
            try (ResultSet rs = ps.executeQuery()) {
                List<Rezervacija> rezultat = new ArrayList<>();
                while (rs.next()) {
                    rezultat.add(izReda(rs));
                }
                return rezultat;
            }
        }
    }

    public long broji(Connection c, Long korisnikId, Long voziloId, String status) throws SQLException {
        List<Object> parametri = new ArrayList<>();
        String uslov = napraviUslov(korisnikId, voziloId, status, parametri);
        String sql = "SELECT COUNT(*) FROM rezervacija" + uslov;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            postaviParametre(ps, parametri);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    public boolean otkazi(Connection c, long id) throws SQLException {
        String sql = "UPDATE rezervacija SET status = 'OTKAZANA' WHERE id = ? AND status = 'AKTIVNA'";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean vrati(Connection c, long id, int kilometraza) throws SQLException {
        String sql = "UPDATE rezervacija SET status = 'VRACENA', kilometraza_pri_vracanju = ? "
                + "WHERE id = ? AND status = 'AKTIVNA'";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, kilometraza);
            ps.setLong(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    private String napraviUslov(Long korisnikId, Long voziloId, String status, List<Object> parametri) {
        List<String> uslovi = new ArrayList<>();
        if (korisnikId != null) {
            uslovi.add("korisnik_id = ?");
            parametri.add(korisnikId);
        }
        if (voziloId != null) {
            uslovi.add("vozilo_id = ?");
            parametri.add(voziloId);
        }
        if (status != null) {
            uslovi.add("status = ?");
            parametri.add(status);
        }
        return uslovi.isEmpty() ? "" : " WHERE " + String.join(" AND ", uslovi);
    }

    private int postaviParametre(PreparedStatement ps, List<Object> parametri) throws SQLException {
        int i = 1;
        for (Object p : parametri) {
            ps.setObject(i++, p);
        }
        return i;
    }

    private Rezervacija izReda(ResultSet rs) throws SQLException {
        Rezervacija r = new Rezervacija();
        r.setId(rs.getLong("id"));
        r.setVoziloId(rs.getLong("vozilo_id"));
        r.setKorisnikId(rs.getLong("korisnik_id"));
        r.setTerminOd(rs.getObject("termin_od", LocalDateTime.class));
        r.setTerminDo(rs.getObject("termin_do", LocalDateTime.class));
        r.setStatus(rs.getString("status"));
        r.setKilometrazaPriVracanju(rs.getObject("kilometraza_pri_vracanju", Integer.class));
        return r;
    }
}