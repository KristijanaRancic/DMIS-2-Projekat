package rs.projekat379.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record RezervacijaZahtev(
        @NotNull Long voziloId,
        @NotNull Long korisnikId,
        @NotNull LocalDateTime terminOd,
        @NotNull LocalDateTime terminDo) {
}