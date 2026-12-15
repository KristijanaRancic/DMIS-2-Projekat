package rs.projekat379.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.projekat379.config.Pravila;
import rs.projekat379.dto.KilometrazaZahtev;
import rs.projekat379.dto.RezervacijaDto;
import rs.projekat379.dto.RezervacijaZahtev;
import rs.projekat379.dto.Stranica;
import rs.projekat379.exception.KonfliktException;
import rs.projekat379.exception.NevalidanZahtevException;
import rs.projekat379.exception.NijePronadjenoException;
import rs.projekat379.model.Korisnik;
import rs.projekat379.model.Rezervacija;
import rs.projekat379.model.Servis;
import rs.projekat379.model.Vozilo;
import rs.projekat379.repository.KorisnikRepository;
import rs.projekat379.repository.RezervacijaRepository;
import rs.projekat379.repository.RezervacijaSpecifikacije;
import rs.projekat379.repository.ServisRepository;
import rs.projekat379.repository.VoziloRepository;

@Service
public class RezervacijaService {

    private static final Set<String> STATUSI = Set.of("AKTIVNA", "OTKAZANA", "VRACENA");

    private final RezervacijaRepository rezervacije;
    private final VoziloRepository vozila;
    private final KorisnikRepository korisnici;
    private final ServisRepository servisi;
    private final EntityManager em;
    private final boolean pesimisticka;
    private final int pauzaMs;

    public RezervacijaService(RezervacijaRepository rezervacije, VoziloRepository vozila,
                              KorisnikRepository korisnici, ServisRepository servisi, EntityManager em,
                              @Value("${zastita:PESIMISTICKA}") String zastita,
                              @Value("${pauza.ms:0}") int pauzaMs) {
        if (!zastita.equals("PESIMISTICKA") && !zastita.equals("OPTIMISTICKA")) {
            throw new IllegalStateException(
                    "Nepoznata zastita: " + zastita + " (dozvoljeno: PESIMISTICKA, OPTIMISTICKA)");
        }
        this.rezervacije = rezervacije;
        this.vozila = vozila;
        this.korisnici = korisnici;
        this.servisi = servisi;
        this.em = em;
        this.pesimisticka = zastita.equals("PESIMISTICKA");
        this.pauzaMs = pauzaMs;
    }

    @Transactional(readOnly = true)
    public RezervacijaDto nadjiPoId(long id) {
        return rezervacije.findById(id)
                .map(RezervacijaDto::iz)
                .orElseThrow(() -> nemaRezervacije(id));
    }

    @Transactional(readOnly = true)
    public Stranica<RezervacijaDto> lista(Long korisnikId, Long voziloId, String status, int page, int size) {
        if (page < 0) {
            throw new NevalidanZahtevException("page ne sme biti negativan");
        }
        if (size < 1 || size > 100) {
            throw new NevalidanZahtevException("size mora biti izmedju 1 i 100");
        }
        if (status != null && !STATUSI.contains(status)) {
            throw new NevalidanZahtevException(
                    "Nepoznat status: " + status + " (dozvoljeno: AKTIVNA, OTKAZANA, VRACENA)");
        }
        Specification<Rezervacija> filter = RezervacijaSpecifikacije.imaKorisnika(korisnikId)
                .and(RezervacijaSpecifikacije.imaVozilo(voziloId))
                .and(RezervacijaSpecifikacije.imaStatus(status));
        return Stranica.iz(rezervacije.findAll(filter, PageRequest.of(page, size, Sort.by("id"))),
                RezervacijaDto::iz);
    }

    @Transactional
    public RezervacijaDto rezervisi(RezervacijaZahtev z) {
        validiraj(z);
        Vozilo v;
        Korisnik k;
        if (pesimisticka) {
            v = vozila.nadjiZaKljucanje(z.voziloId()).orElseThrow(() -> nemaVozila(z.voziloId()));
            k = korisnici.nadjiZaKljucanje(z.korisnikId()).orElseThrow(() -> nemaKorisnika(z.korisnikId()));
        } else {
            v = vozila.findById(z.voziloId()).orElseThrow(() -> nemaVozila(z.voziloId()));
            k = korisnici.findById(z.korisnikId()).orElseThrow(() -> nemaKorisnika(z.korisnikId()));
            em.lock(v, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
        }
        if (!"DOSTUPNO".equals(v.getStatus())) {
            throw new KonfliktException("Vozilo nije dostupno (status: " + v.getStatus() + ")");
        }
        if (rezervacije.countByKorisnikIdAndStatus(k.getId(), "AKTIVNA") >= Pravila.MAX_AKTIVNIH_REZERVACIJA) {
            throw new KonfliktException("Korisnik vec ima " + Pravila.MAX_AKTIVNIH_REZERVACIJA
                    + " aktivne rezervacije");
        }
        if (rezervacije.brojPreklapanja(v.getId(), z.terminOd(), z.terminDo()) > 0) {
            throw new KonfliktException("Vozilo je vec rezervisano u trazenom terminu");
        }
        pauza();
        Rezervacija r = new Rezervacija();
        r.setVozilo(v);
        r.setKorisnik(k);
        r.setTerminOd(z.terminOd());
        r.setTerminDo(z.terminDo());
        r.setStatus("AKTIVNA");
        return RezervacijaDto.iz(rezervacije.save(r));
    }

    @Transactional
    public RezervacijaDto otkazi(long id) {
        Rezervacija r = rezervacije.nadjiZaKljucanje(id).orElseThrow(() -> nemaRezervacije(id));
        if (!"AKTIVNA".equals(r.getStatus())) {
            throw new KonfliktException("Rezervacija nije aktivna");
        }
        r.setStatus("OTKAZANA");
        return RezervacijaDto.iz(r);
    }

    @Transactional
    public RezervacijaDto vrati(long id, KilometrazaZahtev z) {
        Rezervacija r = rezervacije.nadjiZaKljucanje(id).orElseThrow(() -> nemaRezervacije(id));
        if (!"AKTIVNA".equals(r.getStatus())) {
            throw new KonfliktException("Rezervacija nije aktivna");
        }
        Long voziloId = r.getVozilo().getId();
        Vozilo v = vozila.nadjiZaKljucanje(voziloId).orElseThrow(() -> nemaVozila(voziloId));
        int km = z.kilometraza();
        if (km < v.getKilometraza()) {
            throw new NevalidanZahtevException("Kilometraza ne sme biti manja od trenutne ("
                    + v.getKilometraza() + ")");
        }
        r.setStatus("VRACENA");
        r.setKilometrazaPriVracanju(km);
        v.setKilometraza(km);
        if ("DOSTUPNO".equals(v.getStatus()) && km - v.getKmPoslednjegServisa() >= Pravila.PRAG_SERVISA_KM) {
            v.setStatus("NA_SERVISU");
            Servis s = new Servis();
            s.setVozilo(v);
            s.setDatumPocetka(LocalDateTime.now());
            s.setKilometrazaPriServisu(km);
            s.setNapomena("Automatsko slanje na servis");
            servisi.save(s);
        }
        return RezervacijaDto.iz(r);
    }

    private void pauza() {
        if (pauzaMs > 0) {
            try {
                Thread.sleep(pauzaMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void validiraj(RezervacijaZahtev z) {
        if (!z.terminOd().isBefore(z.terminDo())) {
            throw new NevalidanZahtevException("terminOd mora biti pre terminDo");
        }
        if (z.terminOd().isBefore(LocalDateTime.now())) {
            throw new NevalidanZahtevException("Termin ne sme poceti u proslosti");
        }
        if (Duration.between(z.terminOd(), z.terminDo())
                .compareTo(Duration.ofDays(Pravila.NAJDUZI_TERMIN_DANA)) > 0) {
            throw new NevalidanZahtevException("Termin moze trajati najvise "
                    + Pravila.NAJDUZI_TERMIN_DANA + " dana");
        }
    }

    private NijePronadjenoException nemaRezervacije(long id) {
        return new NijePronadjenoException("Rezervacija sa id " + id + " ne postoji");
    }

    private NijePronadjenoException nemaVozila(long id) {
        return new NijePronadjenoException("Vozilo sa id " + id + " ne postoji");
    }

    private NijePronadjenoException nemaKorisnika(long id) {
        return new NijePronadjenoException("Korisnik sa id " + id + " ne postoji");
    }
}