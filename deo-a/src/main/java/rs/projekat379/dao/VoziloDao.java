package rs.projekat379.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import rs.projekat379.model.Vozilo;

public class VoziloDao {

    private static final String KOLONE =
        "id, registracija, marka, model, kategorija, godina_proizvodnje, "
        + "status, kilometraza, km_poslednjeg_servisa, version";

    public Optional<Vozilo> nadjiPoId(Connection c, long id) throws SQLException {
        String sql = "SELECT " + KOLONE + " FROM vozilo WHERE id = ?";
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