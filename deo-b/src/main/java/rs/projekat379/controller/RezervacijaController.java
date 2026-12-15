package rs.projekat379.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import rs.projekat379.dto.KilometrazaZahtev;
import rs.projekat379.dto.RezervacijaDto;
import rs.projekat379.dto.RezervacijaZahtev;
import rs.projekat379.dto.Stranica;
import rs.projekat379.service.RezervacijaService;

@RestController
@RequestMapping("/rezervacije")
@Tag(name = "Rezervacije", description = "Rezervacija, otkazivanje i vraćanje vozila")
public class RezervacijaController {

    private final RezervacijaService servis;

    public RezervacijaController(RezervacijaService servis) {
        this.servis = servis;
    }

    @Operation(summary = "Lista rezervacija sa filterima po korisniku, vozilu i statusu i straničenjem")
    @GetMapping
    public Stranica<RezervacijaDto> lista(
            @RequestParam(name = "korisnikId", required = false) Long korisnikId,
            @RequestParam(name = "voziloId", required = false) Long voziloId,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return servis.lista(korisnikId, voziloId, status, page, size);
    }

    @Operation(summary = "Rezervacija vozila za termin")
    @PostMapping
    public ResponseEntity<RezervacijaDto> rezervisi(@Valid @RequestBody RezervacijaZahtev zahtev) {
        RezervacijaDto r = servis.rezervisi(zahtev);
        URI lokacija = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(r.id()).toUri();
        return ResponseEntity.created(lokacija).body(r);
    }

    @Operation(summary = "Čitanje rezervacije po id-u")
    @GetMapping("/{id}")
    public RezervacijaDto nadji(@PathVariable("id") long id) {
        return servis.nadjiPoId(id);
    }

    @Operation(summary = "Otkazivanje rezervacije")
    @PostMapping("/{id}/otkazi")
    public RezervacijaDto otkazi(@PathVariable("id") long id) {
        return servis.otkazi(id);
    }

    @Operation(summary = "Vraćanje vozila sa upisom kilometraže")
    @PostMapping("/{id}/vrati")
    public RezervacijaDto vrati(@PathVariable("id") long id, @Valid @RequestBody KilometrazaZahtev zahtev) {
        return servis.vrati(id, zahtev);
    }
}