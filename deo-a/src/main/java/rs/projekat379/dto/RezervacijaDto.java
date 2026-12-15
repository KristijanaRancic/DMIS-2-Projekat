package rs.projekat379.dto;

import java.time.LocalDateTime;
import rs.projekat379.model.Rezervacija;

public class RezervacijaDto {

    private Long id;
    private long voziloId;
    private long korisnikId;
    private LocalDateTime terminOd;
    private LocalDateTime terminDo;
    private String status;
    private Integer kilometrazaPriVracanju;

    public static RezervacijaDto iz(Rezervacija r) {
        RezervacijaDto d = new RezervacijaDto();
        d.id = r.getId();
        d.voziloId = r.getVoziloId();
        d.korisnikId = r.getKorisnikId();
        d.terminOd = r.getTerminOd();
        d.terminDo = r.getTerminDo();
        d.status = r.getStatus();
        d.kilometrazaPriVracanju = r.getKilometrazaPriVracanju();
        return d;
    }

    public Long getId() { return id; }
    public long getVoziloId() { return voziloId; }
    public long getKorisnikId() { return korisnikId; }
    public LocalDateTime getTerminOd() { return terminOd; }
    public LocalDateTime getTerminDo() { return terminDo; }
    public String getStatus() { return status; }
    public Integer getKilometrazaPriVracanju() { return kilometrazaPriVracanju; }
}