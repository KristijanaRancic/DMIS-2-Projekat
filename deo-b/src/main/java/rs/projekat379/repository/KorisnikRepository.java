package rs.projekat379.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.projekat379.model.Korisnik;

public interface KorisnikRepository extends JpaRepository<Korisnik, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select k from Korisnik k where k.id = :id")
    Optional<Korisnik> nadjiZaKljucanje(@Param("id") Long id);
}