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
@Table(name = "servis")
public class Servis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vozilo_id", nullable = false)
    private Vozilo vozilo;

    @Column(name = "datum_pocetka", nullable = false)
    private LocalDateTime datumPocetka;

    @Column(name = "kilometraza_pri_servisu", nullable = false)
    private int kilometrazaPriServisu;

    @Column(length = 200)
    private String napomena;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Vozilo getVozilo() { return vozilo; }
    public void setVozilo(Vozilo vozilo) { this.vozilo = vozilo; }
    public LocalDateTime getDatumPocetka() { return datumPocetka; }
    public void setDatumPocetka(LocalDateTime datumPocetka) { this.datumPocetka = datumPocetka; }
    public int getKilometrazaPriServisu() { return kilometrazaPriServisu; }
    public void setKilometrazaPriServisu(int k) { this.kilometrazaPriServisu = k; }
    public String getNapomena() { return napomena; }
    public void setNapomena(String napomena) { this.napomena = napomena; }
}