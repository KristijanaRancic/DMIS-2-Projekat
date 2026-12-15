package rs.projekat379.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import rs.projekat379.model.Vozilo;

public class VoziloDao {

    private static final String KOLONE =
        "id, registracija, marka, model, kategorija, godina_proizvodnje, "
        + "status, kilometraza, km_poslednjeg_servisa, version";

    public Optional<Vozilo> nadjiPoId(Connection c, long id) throws SQLException {
        return citaj(c, id, "");
    }

    public Optional<Vozilo> nadjiPoIdZakljucaj(Connection c, long id) throws SQLException {
        return citaj(c, id, " FOR UPDATE");
    }

    private Optional<Vozilo> citaj(Connection c, long id, String sufiks) throws SQLException {
        String sql = "SELECT " + KOLONE + " FROM vozilo WHERE id = ?" + sufiks;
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

    public boolean povecajVerziju(Connection c, long id, long ocekivanaVerzija) throws SQLException {
        String sql = "UPDATE vozilo SET version = version + 1 WHERE id = ? AND version = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setLong(2, ocekivanaVerzija);
            return ps.executeUpdate() == 1;
        }
    }
    
       
    

    public List<Vozilo> lista(Connection c, String status, String kategorija,
                              int page, int size) throws SQLException {
        List<Object> parametri = new ArrayList<>();
        String uslov = napraviUslov(status, kategorija, parametri);
        String sql = "SELECT " + KOLONE + " FROM vozilo" + uslov
                + " ORDER BY id LIMIT ? OFFSET ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            int i = postaviParametre(ps, parametri);
            ps.setInt(i++, size);
            ps.setInt(i, page * size);
            try (ResultSet rs = ps.executeQuery()) {
                List<Vozilo> rezultat = new ArrayList<>();
                while (rs.next()) {
                    rezultat.add(izReda(rs));
                }
                return rezultat;
            }
        }
    }

    public long broji(Connection c, String status, String kategorija) throws SQLException {
        List<Object> parametri = new ArrayList<>();
        String uslov = napraviUslov(status, kategorija, parametri);
        String sql = "SELECT COUNT(*) FROM vozilo" + uslov;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            postaviParametre(ps, parametri);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    private String napraviUslov(String status, String kategorija, List<Object> parametri) {
        StringBuilder sb = new StringBuilder();
        if (status != null) {
            sb.append(" WHERE status = ?");
            parametri.add(status);
        }
        if (kategorija != null) {
            sb.append(sb.length() == 0 ? " WHERE" : " AND").append(" kategorija = ?");
            parametri.add(kategorija);
        }
        return sb.toString();
    }

    private int postaviParametre(PreparedStatement ps, List<Object> parametri) throws SQLException {
        int i = 1;
        for (Object p : parametri) {
            ps.setObject(i++, p);
        }
        return i;
    }
    
    public boolean postojiRegistracija(Connection c, String registracija) throws SQLException {
        String sql = "SELECT COUNT(*) FROM vozilo WHERE registracija = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, registracija);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1) > 0;
            }
        }
    }

    public long unesi(Connection c, Vozilo v) throws SQLException {
        String sql = "INSERT INTO vozilo (registracija, marka, model, kategorija, "
                + "godina_proizvodnje, status, kilometraza, km_poslednjeg_servisa) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, v.getRegistracija());
            ps.setString(2, v.getMarka());
            ps.setString(3, v.getModel());
            ps.setString(4, v.getKategorija());
            ps.setInt(5, v.getGodinaProizvodnje());
            ps.setString(6, v.getStatus());
            ps.setInt(7, v.getKilometraza());
            ps.setInt(8, v.getKmPoslednjegServisa());
            ps.executeUpdate();
            try (ResultSet kljucevi = ps.getGeneratedKeys()) {
                kljucevi.next();
                return kljucevi.getLong(1);
            }
        }
    }
    
    public void azuriraj(Connection c, long id, int kilometraza, String status) throws SQLException {
        String sql = "UPDATE vozilo SET kilometraza = ?, status = ?, version = version + 1 WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, kilometraza);
            ps.setString(2, status);
            ps.setLong(3, id);
            ps.executeUpdate();
        }
    }

    public void zavrsiServis(Connection c, long id) throws SQLException {
        String sql = "UPDATE vozilo SET status = 'DOSTUPNO', km_poslednjeg_servisa = kilometraza, "
                + "version = version + 1 WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }
    
    public boolean postojiRegistracijaOsimVozila(Connection c, String registracija, long id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM vozilo WHERE registracija = ? AND id <> ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, registracija);
            ps.setLong(2, id);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1) > 0;
            }
        }
    }

    public void azurirajPodatke(Connection c, Vozilo v) throws SQLException {
        String sql = "UPDATE vozilo SET registracija = ?, marka = ?, model = ?, kategorija = ?, "
                + "godina_proizvodnje = ?, version = version + 1 WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, v.getRegistracija());
            ps.setString(2, v.getMarka());
            ps.setString(3, v.getModel());
            ps.setString(4, v.getKategorija());
            ps.setInt(5, v.getGodinaProizvodnje());
            ps.setLong(6, v.getId());
            ps.executeUpdate();
        }
    }

    public void obrisi(Connection c, long id) throws SQLException {
        String sql = "DELETE FROM vozilo WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Vozilo izReda(ResultSet rs) throws SQLException {
        Vozilo v = new Vozilo();
        v.setId(rs.getLong("id"));
        v.setRegistracija(rs.getString("registracija"));
        v.setMarka(rs.getString("marka"));
        v.setModel(rs.getString("model"));
        v.setKategorija(rs.getString("kategorija"));
        v.setGodinaProizvodnje(rs.getInt("godina_proizvodnje"));
        v.setStatus(rs.getString("status"));
        v.setKilometraza(rs.getInt("kilometraza"));
        v.setKmPoslednjegServisa(rs.getInt("km_poslednjeg_servisa"));
        v.setVersion(rs.getLong("version"));
        return v;
    }
}