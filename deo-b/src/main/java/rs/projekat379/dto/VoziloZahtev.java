package rs.projekat379.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record VoziloZahtev(
        @NotBlank @Size(max = 20) String registracija,
        @NotBlank @Size(max = 50) String marka,
        @NotBlank @Size(max = 50) String model,
        @NotBlank @Size(max = 20) String kategorija,
        @NotNull @Min(1990) Integer godinaProizvodnje,
        @PositiveOrZero Integer kilometraza) {
}