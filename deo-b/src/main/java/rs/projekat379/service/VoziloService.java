package rs.projekat379.service;

import java.time.Year;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.projekat379.config.Pravila;
import rs.projekat379.dto.VoziloZahtev;
import rs.projekat379.exception.KonfliktException;
import rs.projekat379.exception.NevalidanZahtevException;
import rs.projekat379.exception.NijePronadjenoException;
import rs.projekat379.model.Vozilo;
import rs.projekat379.repository.VoziloRepository;
import rs.projekat379.repository.VoziloSpecifikacije;

@Service
public class VoziloService {

    private static final Set<String> STATUSI = Set.of("DOSTUPNO", "NA_SERVISU");

    private final VoziloRepository repo;

    public VoziloService(VoziloRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public Vozilo nadjiPoId(long id) {
        return repo.findById(id)
                .orElseThrow(() -> new NijePronadjenoException("Vozilo sa id " + id + " ne postoji"));
    }

    @Transactional(readOnly = true)
    public Page<Vozilo> lista(String status, String kategorija, int page, int size) {
        if (page < 0) {
            throw new NevalidanZahtevException("page ne sme biti negativan");
        }
        if (size < 1 || size > 100) {
            throw new NevalidanZahtevException("size mora biti izmedju 1 i 100");
        }
        if (status != null && !STATUSI.contains(status)) {
            throw new NevalidanZahtevException(
                    "Nepoznat status: " + status + " (dozvoljeno: DOSTUPNO, NA_SERVISU)");
        }
        Specification<Vozilo> filter = VoziloSpecifikacije.imaStatus(status)
                .and(VoziloSpecifikacije.imaKategoriju(kategorija));
        return repo.findAll(filter, PageRequest.of(page, size, Sort.by("id")));
    }

    @Transactional
    public Vozilo dodaj(VoziloZahtev z) {
        proveriGodinu(z.godinaProizvodnje());
        String registracija = z.registracija().trim().toUpperCase();
        if (repo.count() >= Pravila.KAPACITET_VOZILA) {
            throw new KonfliktException("Vozni park je pun (najvise " + Pravila.KAPACITET_VOZILA + " vozila)");
        }
        if (repo.existsByRegistracija(registracija)) {
            throw new KonfliktException("Vozilo sa registracijom " + registracija + " vec postoji");
        }
        Vozilo v = new Vozilo();
        v.setRegistracija(registracija);
        v.setMarka(z.marka().trim());
        v.setModel(z.model().trim());
        v.setKategorija(z.kategorija().trim().toUpperCase());
        v.setGodinaProizvodnje(z.godinaProizvodnje());
        v.setStatus("DOSTUPNO");
        int km = z.kilometraza() == null ? 0 : z.kilometraza();
        v.setKilometraza(km);
        v.setKmPoslednjegServisa(km);
        return repo.save(v);
    }

    @Transactional
    public Vozilo izmeni(long id, VoziloZahtev z) {
        proveriGodinu(z.godinaProizvodnje());
        Vozilo v = nadjiPoId(id);
        String registracija = z.registracija().trim().toUpperCase();
        if (repo.existsByRegistracijaAndIdNot(registracija, id)) {
            throw new KonfliktException("Vozilo sa registracijom " + registracija + " vec postoji");
        }
        v.setRegistracija(registracija);
        v.setMarka(z.marka().trim());
        v.setModel(z.model().trim());
        v.setKategorija(z.kategorija().trim().toUpperCase());
        v.setGodinaProizvodnje(z.godinaProizvodnje());
        return v;
    }

    @Transactional
    public void obrisi(long id) {
        Vozilo v = nadjiPoId(id);
        try {
            repo.delete(v);
            repo.flush();
        } catch (DataIntegrityViolationException e) {
            throw new KonfliktException("Vozilo ima rezervacije ili servise i ne moze se obrisati");
        }
    }

    private void proveriGodinu(Integer godina) {
        int najvisa = Year.now().getValue() + 1;
        if (godina > najvisa) {
            throw new NevalidanZahtevException("godinaProizvodnje mora biti izmedju 1990 i " + najvisa);
        }
    }
}