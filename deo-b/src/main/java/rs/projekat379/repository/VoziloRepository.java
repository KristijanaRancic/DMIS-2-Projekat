package rs.projekat379.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.projekat379.model.Vozilo;

public interface VoziloRepository extends JpaRepository<Vozilo, Long>, JpaSpecificationExecutor<Vozilo> {

    boolean existsByRegistracija(String registracija);

    boolean existsByRegistracijaAndIdNot(String registracija, Long id);

    @Query("select v from Vozilo v where v.status = 'DOSTUPNO' and v.kilometraza - v.kmPoslednjegServisa >= :prag")
    List<Vozilo> zaServis(@Param("prag") int prag);
}