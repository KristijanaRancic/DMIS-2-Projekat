package rs.projekat379.repository;

import org.springframework.data.jpa.domain.Specification;
import rs.projekat379.model.Rezervacija;

public final class RezervacijaSpecifikacije {

    private RezervacijaSpecifikacije() {
    }

    public static Specification<Rezervacija> imaKorisnika(Long korisnikId) {
        return (root, query, cb) -> korisnikId == null ? null
                : cb.equal(root.get("korisnik").get("id"), korisnikId);
    }

    public static Specification<Rezervacija> imaVozilo(Long voziloId) {
        return (root, query, cb) -> voziloId == null ? null
                : cb.equal(root.get("vozilo").get("id"), voziloId);
    }

    public static Specification<Rezervacija> imaStatus(String status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }
}