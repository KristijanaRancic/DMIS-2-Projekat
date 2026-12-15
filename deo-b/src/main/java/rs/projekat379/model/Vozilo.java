package rs.projekat379.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "vozilo")
public class Vozilo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String registracija;

    @Column(nullable = false, length = 50)
    private String marka;

    @Column(nullable = false, length = 50)
    private String model;

    @Column(nullable = false, length = 20)
    private String kategorija;

    @Column(name = "godina_proizvodnje", nullable = false)
    private int godinaProizvodnje;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(nullable = false)
    private int kilometraza;

    @Column(name = "km_poslednjeg_servisa", nullable = false)
    private int kmPoslednjegServisa;

    @Version
    @Column(nullable = false)
    private long version;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRegistracija() { return registracija; }
    public void setRegistracija(String registracija) { this.registracija = registracija; }
    public String getMarka() { return marka; }
    public void setMarka(String marka) { this.marka = marka; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getKategorija() { return kategorija; }
    public void setKategorija(String kategorija) { this.kategorija = kategorija; }
    public int getGodinaProizvodnje() { return godinaProizvodnje; }
    public void setGodinaProizvodnje(int godinaProizvodnje) { this.godinaProizvodnje = godinaProizvodnje; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getKilometraza() { return kilometraza; }
    public void setKilometraza(int kilometraza) { this.kilometraza = kilometraza; }
    public int getKmPoslednjegServisa() { return kmPoslednjegServisa; }
    public void setKmPoslednjegServisa(int kmPoslednjegServisa) { this.kmPoslednjegServisa = kmPoslednjegServisa; }
    public long getVersion() { return version; }
}