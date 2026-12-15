package rs.projekat379.exception;

public class KonfliktException extends PoslovnaGreska {

    public KonfliktException(String poruka) {
        super(409, "KONFLIKT", poruka);
    }
}