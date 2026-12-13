package rs.projekat379.exception;

public class NijePronadjenoException extends PoslovnaGreska {

    public NijePronadjenoException(String poruka) {
        super(404, "NIJE_PRONADJENO", poruka);
    }
}