package rs.projekat379.model;

public class Vozilo {

    private Long id;
    private String registracija;
    private String marka;
    private String model;
    private String kategorija;
    private int godinaProizvodnje;
    private String status;
    private int kilometraza;
    private int kmPoslednjegServisa;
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
    public void setVersion(long version) { this.version = version; }
}