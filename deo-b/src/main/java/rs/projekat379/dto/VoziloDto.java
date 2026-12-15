package rs.projekat379.dto;

import rs.projekat379.model.Vozilo;

public record VoziloDto(Long id, String registracija, String marka, String model, String kategorija,
                        int godinaProizvodnje, String status, int kilometraza, int kmPoslednjegServisa) {

    public static VoziloDto iz(Vozilo v) {
        return new VoziloDto(v.getId(), v.getRegistracija(), v.getMarka(), v.getModel(), v.getKategorija(),
                v.getGodinaProizvodnje(), v.getStatus(), v.getKilometraza(), v.getKmPoslednjegServisa());
    }
}