package rs.projekat379.dto;

import java.time.LocalDateTime;

public class RezervacijaZahtev {

    private Long voziloId;
    private Long korisnikId;
    private LocalDateTime terminOd;
    private LocalDateTime terminDo;

    public Long getVoziloId() { return voziloId; }
    public void setVoziloId(Long voziloId) { this.voziloId = voziloId; }

    public Long getKorisnikId() { return korisnikId; }
    public void setKorisnikId(Long korisnikId) { this.korisnikId = korisnikId; }

    public LocalDateTime getTerminOd() { return terminOd; }
    public void setTerminOd(LocalDateTime terminOd) { this.terminOd = terminOd; }

    public LocalDateTime getTerminDo() { return terminDo; }
    public void setTerminDo(LocalDateTime terminDo) { this.terminDo = terminDo; }
}