package rs.projekat379.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class KorisnikDao {

    public boolean postoji(Connection c, long id) throws SQLException {
        return proveri(c, id, "");
    }

    public boolean zakljucaj(Connection c, long id) throws SQLException {
        return proveri(c, id, " FOR UPDATE");
    }

    private boolean proveri(Connection c, long id, String sufiks) throws SQLException {
        String sql = "SELECT id FROM korisnik WHERE id = ?" + sufiks;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}