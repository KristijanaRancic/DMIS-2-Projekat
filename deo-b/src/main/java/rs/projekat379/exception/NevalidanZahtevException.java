package rs.projekat379.exception;

public class NevalidanZahtevException extends PoslovnaGreska {

    public NevalidanZahtevException(String poruka) {
        super(400, "NEVALIDAN_ZAHTEV", poruka);
    }
}