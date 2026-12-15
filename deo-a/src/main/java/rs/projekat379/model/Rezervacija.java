package rs.projekat379.model;

import java.time.LocalDateTime;

public class Rezervacija {

    private Long id;
    private long voziloId;
    private long korisnikId;
    private LocalDateTime terminOd;
    private LocalDateTime terminDo;
    private String status;
    private Integer kilometrazaPriVracanju;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public long getVoziloId() { return voziloId; }
    public void setVoziloId(long voziloId) { this.voziloId = voziloId; }

    public long getKorisnikId() { return korisnikId; }
    public void setKorisnikId(long korisnikId) { this.korisnikId = korisnikId; }

    public LocalDateTime getTerminOd() { return terminOd; }
    public void setTerminOd(LocalDateTime terminOd) { this.terminOd = terminOd; }

    public LocalDateTime getTerminDo() { return terminDo; }
    public void setTerminDo(LocalDateTime terminDo) { this.terminDo = terminDo; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getKilometrazaPriVracanju() { return kilometrazaPriVracanju; }
    public void setKilometrazaPriVracanju(Integer k) { this.kilometrazaPriVracanju = k; }
}