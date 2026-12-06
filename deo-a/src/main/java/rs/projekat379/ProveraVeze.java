package rs.projekat379;

import rs.projekat379.exception.NijePronadjenoException;
import rs.projekat379.model.Vozilo;
import rs.projekat379.service.VoziloService;

public class ProveraVeze {
    public static void main(String[] args) {
        VoziloService servis = new VoziloService();

        Vozilo v = servis.nadjiPoId(1);
        System.out.println(v.getRegistracija() + " " + v.getMarka() + " " + v.getModel());

        try {
            servis.nadjiPoId(99);
        } catch (NijePronadjenoException e) {
            System.out.println("Greska: " + e.getMessage());
        }
    }
}