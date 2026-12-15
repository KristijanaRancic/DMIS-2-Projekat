package rs.projekat379.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.projekat379.exception.KonfliktException;
import rs.projekat379.exception.NijePronadjenoException;
import rs.projekat379.model.Vozilo;
import rs.projekat379.repository.VoziloRepository;

@Service
public class ServisService {

    private final VoziloRepository vozila;

    public ServisService(VoziloRepository vozila) {
        this.vozila = vozila;
    }

    @Transactional
    public void zavrsi(long voziloId) {
        Vozilo v = vozila.nadjiZaKljucanje(voziloId)
                .orElseThrow(() -> new NijePronadjenoException("Vozilo sa id " + voziloId + " ne postoji"));
        if (!"NA_SERVISU".equals(v.getStatus())) {
            throw new KonfliktException("Vozilo nije na servisu");
        }
        v.setStatus("DOSTUPNO");
        v.setKmPoslednjegServisa(v.getKilometraza());
    }
}