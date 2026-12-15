package rs.projekat379.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import rs.projekat379.dto.Stranica;
import rs.projekat379.dto.VoziloDto;
import rs.projekat379.dto.VoziloZahtev;
import rs.projekat379.model.Vozilo;
import rs.projekat379.service.VoziloService;

@RestController
@RequestMapping("/vozila")
@Tag(name = "Vozila", description = "Upravljanje vozilima u voznom parku")
public class VoziloController {

    private final VoziloService servis;

    public VoziloController(VoziloService servis) {
        this.servis = servis;
    }

    @Operation(summary = "Lista vozila sa filterom po statusu i kategoriji i straničenjem")
    @GetMapping
    public Stranica<VoziloDto> lista(
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "kategorija", required = false) String kategorija,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return Stranica.iz(servis.lista(status, kategorija, page, size), VoziloDto::iz);
    }

    @Operation(summary = "Čitanje vozila po id-u")
    @GetMapping("/{id}")
    public VoziloDto nadji(@PathVariable("id") long id) {
        return VoziloDto.iz(servis.nadjiPoId(id));
    }

    @Operation(summary = "Dodavanje novog vozila")
    @PostMapping
    public ResponseEntity<VoziloDto> dodaj(@Valid @RequestBody VoziloZahtev zahtev) {
        Vozilo v = servis.dodaj(zahtev);
        URI lokacija = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(v.getId()).toUri();
        return ResponseEntity.created(lokacija).body(VoziloDto.iz(v));
    }

    @Operation(summary = "Izmena podataka o vozilu")
    @PutMapping("/{id}")
    public VoziloDto izmeni(@PathVariable("id") long id, @Valid @RequestBody VoziloZahtev zahtev) {
        return VoziloDto.iz(servis.izmeni(id, zahtev));
    }

    @Operation(summary = "Brisanje vozila bez istorije")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> obrisi(@PathVariable("id") long id) {
        servis.obrisi(id);
        return ResponseEntity.noContent().build();
    }
}