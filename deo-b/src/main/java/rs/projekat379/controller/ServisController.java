package rs.projekat379.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.projekat379.service.ServisService;

@RestController
@RequestMapping("/servisi")
@Tag(name = "Servisi", description = "Servisiranje vozila")
public class ServisController {

    private final ServisService servis;

    public ServisController(ServisService servis) {
        this.servis = servis;
    }

    @Operation(summary = "Završetak servisa vozila")
    @PostMapping("/vozilo/{voziloId}/zavrsi")
    public ResponseEntity<Void> zavrsi(@PathVariable("voziloId") long voziloId) {
        servis.zavrsi(voziloId);
        return ResponseEntity.noContent().build();
    }
}