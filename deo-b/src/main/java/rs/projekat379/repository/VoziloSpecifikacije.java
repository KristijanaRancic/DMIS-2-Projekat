package rs.projekat379.repository;

import org.springframework.data.jpa.domain.Specification;
import rs.projekat379.model.Vozilo;

public final class VoziloSpecifikacije {

    private VoziloSpecifikacije() {
    }

    public static Specification<Vozilo> imaStatus(String status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<Vozilo> imaKategoriju(String kategorija) {
        return (root, query, cb) -> kategorija == null ? null : cb.equal(root.get("kategorija"), kategorija);
    }
}