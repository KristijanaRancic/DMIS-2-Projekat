package rs.projekat379.exception;

public class PoslovnaGreska extends RuntimeException {

    private final int status;
    private final String oznaka;

    public PoslovnaGreska(int status, String oznaka, String poruka) {
        super(poruka);
        this.status = status;
        this.oznaka = oznaka;
    }

    public int getStatus() { return status; }
    public String getOznaka() { return oznaka; }
}