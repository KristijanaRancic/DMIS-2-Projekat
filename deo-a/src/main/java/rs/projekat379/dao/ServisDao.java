package rs.projekat379.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

public class ServisDao {

    public long unesi(Connection c, long voziloId, int kilometraza, String napomena) throws SQLException {
        String sql = "INSERT INTO servis (vozilo_id, datum_pocetka, kilometraza_pri_servisu, napomena) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, voziloId);
            ps.setObject(2, LocalDateTime.now());
            ps.setInt(3, kilometraza);
            ps.setString(4, napomena);
            ps.executeUpdate();
            try (ResultSet kljucevi = ps.getGeneratedKeys()) {
                kljucevi.next();
                return kljucevi.getLong(1);
            }
        }
    }
}