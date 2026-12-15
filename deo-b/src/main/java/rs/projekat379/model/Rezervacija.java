package rs.projekat379.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "rezervacija")
public class Rezervacija {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vozilo_id", nullable = false)
    private Vozilo vozilo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "korisnik_id", nullable = false)
    private Korisnik korisnik;

    @Column(name = "termin_od", nullable = false)
    private LocalDateTime terminOd;

    @Column(name = "termin_do", nullable = false)
    private LocalDateTime terminDo;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "kilometraza_pri_vracanju")
    private Integer kilometrazaPriVracanju;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Vozilo getVozilo() { return vozilo; }
    public void setVozilo(Vozilo vozilo) { this.vozilo = vozilo; }
    public Korisnik getKorisnik() { return korisnik; }
    public void setKorisnik(Korisnik korisnik) { this.korisnik = korisnik; }
    public LocalDateTime getTerminOd() { return terminOd; }
    public void setTerminOd(LocalDateTime terminOd) { this.terminOd = terminOd; }
    public LocalDateTime getTerminDo() { return terminDo; }
    public void setTerminDo(LocalDateTime terminDo) { this.terminDo = terminDo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getKilometrazaPriVracanju() { return kilometrazaPriVracanju; }
    public void setKilometrazaPriVracanju(Integer k) { this.kilometrazaPriVracanju = k; }
}