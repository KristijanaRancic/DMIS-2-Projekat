package rs.projekat379.exception;

public class NijePronadjenoException extends RuntimeException {

    public NijePronadjenoException(String poruka) {
        super(poruka);
    }
}