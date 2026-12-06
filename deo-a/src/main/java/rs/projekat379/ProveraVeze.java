package rs.projekat379;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import rs.projekat379.config.Baza;

public class ProveraVeze {
    public static void main(String[] args) throws Exception {
        try (Connection c = Baza.izvor().getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM vozilo");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            System.out.println("Broj vozila u bazi: " + rs.getInt(1));
        }
    }
}