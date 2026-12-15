package rs.projekat379.dto;

import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

public record Stranica<T>(List<T> sadrzaj, int page, int size, long ukupnoElemenata, int ukupnoStranica) {

    public static <E, T> Stranica<T> iz(Page<E> strana, Function<E, T> pretvaranje) {
        return new Stranica<>(
                strana.getContent().stream().map(pretvaranje).toList(),
                strana.getNumber(),
                strana.getSize(),
                strana.getTotalElements(),
                strana.getTotalPages());
    }
}