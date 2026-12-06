package rs.projekat379.dto;

import rs.projekat379.model.Vozilo;

public class VoziloDto {

    private Long id;
    private String registracija;
    private String marka;
    private String model;
    private String kategorija;
    private int godinaProizvodnje;
    private String status;
    private int kilometraza;
    private int kmPoslednjegServisa;

    public static VoziloDto iz(Vozilo v) {
        VoziloDto d = new VoziloDto();
        d.id = v.getId();
        d.registracija = v.getRegistracija();
        d.marka = v.getMarka();
        d.model = v.getModel();
        d.kategorija = v.getKategorija();
        d.godinaProizvodnje = v.getGodinaProizvodnje();
        d.status = v.getStatus();
        d.kilometraza = v.getKilometraza();
        d.kmPoslednjegServisa = v.getKmPoslednjegServisa();
        return d;
    }

    public Long getId() { return id; }
    public String getRegistracija() { return registracija; }
    public String getMarka() { return marka; }
    public String getModel() { return model; }
    public String getKategorija() { return kategorija; }
    public int getGodinaProizvodnje() { return godinaProizvodnje; }
    public String getStatus() { return status; }
    public int getKilometraza() { return kilometraza; }
    public int getKmPoslednjegServisa() { return kmPoslednjegServisa; }
}