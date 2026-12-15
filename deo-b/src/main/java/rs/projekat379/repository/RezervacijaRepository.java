package rs.projekat379.repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.projekat379.model.Rezervacija;

public interface RezervacijaRepository extends JpaRepository<Rezervacija, Long>, JpaSpecificationExecutor<Rezervacija> {

    long countByKorisnikIdAndStatus(Long korisnikId, String status);

    @Query("select count(r) from Rezervacija r where r.vozilo.id = :voziloId and r.status = 'AKTIVNA' "
            + "and r.terminOd < :terminDo and r.terminDo > :terminOd")
    long brojPreklapanja(@Param("voziloId") Long voziloId,
                         @Param("terminOd") LocalDateTime terminOd,
                         @Param("terminDo") LocalDateTime terminDo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Rezervacija r where r.id = :id")
    Optional<Rezervacija> nadjiZaKljucanje(@Param("id") Long id);

    @Override
    @EntityGraph(attributePaths = {"vozilo", "korisnik"})
    Page<Rezervacija> findAll(Specification<Rezervacija> spec, Pageable pageable);
}