package rs.projekat379.dto;

public class GreskaDto {

    private final int status;
    private final String greska;
    private final String poruka;

    public GreskaDto(int status, String greska, String poruka) {
        this.status = status;
        this.greska = greska;
        this.poruka = poruka;
    }

    public int getStatus() { return status; }
    public String getGreska() { return greska; }
    public String getPoruka() { return poruka; }
}