package rs.projekat379.dto;

public class VoziloZahtev {

    private String registracija;
    private String marka;
    private String model;
    private String kategorija;
    private Integer godinaProizvodnje;
    private Integer kilometraza;

    public String getRegistracija() { return registracija; }
    public void setRegistracija(String registracija) { this.registracija = registracija; }

    public String getMarka() { return marka; }
    public void setMarka(String marka) { this.marka = marka; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getKategorija() { return kategorija; }
    public void setKategorija(String kategorija) { this.kategorija = kategorija; }

    public Integer getGodinaProizvodnje() { return godinaProizvodnje; }
    public void setGodinaProizvodnje(Integer godinaProizvodnje) { this.godinaProizvodnje = godinaProizvodnje; }

    public Integer getKilometraza() { return kilometraza; }
    public void setKilometraza(Integer kilometraza) { this.kilometraza = kilometraza; }
}