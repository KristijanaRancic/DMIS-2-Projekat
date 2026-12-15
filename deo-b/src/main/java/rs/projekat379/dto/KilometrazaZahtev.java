package rs.projekat379.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record KilometrazaZahtev(@NotNull @PositiveOrZero Integer kilometraza) {
}