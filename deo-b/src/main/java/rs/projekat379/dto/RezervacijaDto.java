package rs.projekat379.dto;

import java.time.LocalDateTime;
import rs.projekat379.model.Rezervacija;

public record RezervacijaDto(Long id, Long voziloId, Long korisnikId, LocalDateTime terminOd,
                             LocalDateTime terminDo, String status, Integer kilometrazaPriVracanju) {

    public static RezervacijaDto iz(Rezervacija r) {
        return new RezervacijaDto(r.getId(), r.getVozilo().getId(), r.getKorisnik().getId(),
                r.getTerminOd(), r.getTerminDo(), r.getStatus(), r.getKilometrazaPriVracanju());
    }
}