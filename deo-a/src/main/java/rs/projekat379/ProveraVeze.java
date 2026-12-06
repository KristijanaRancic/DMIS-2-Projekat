package rs.projekat379;

import java.sql.Connection;
import java.util.Optional;
import rs.projekat379.config.Baza;
import rs.projekat379.dao.VoziloDao;
import rs.projekat379.model.Vozilo;

public class ProveraVeze {
    public static void main(String[] args) throws Exception {
        VoziloDao dao = new VoziloDao();
        try (Connection c = Baza.izvor().getConnection()) {
            Optional<Vozilo> v = dao.nadjiPoId(c, 1);
            if (v.isPresent()) {
                System.out.println(v.get().getRegistracija() + " "
                    + v.get().getMarka() + " " + v.get().getModel());
            } else {
                System.out.println("Vozilo ne postoji");
            }
        }
    }
}