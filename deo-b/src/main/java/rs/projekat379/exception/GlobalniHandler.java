package rs.projekat379.exception;

import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalniHandler extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalniHandler.class);

    @ExceptionHandler(PoslovnaGreska.class)
    public ProblemDetail poslovna(PoslovnaGreska e) {
        return problem(e.getStatus(), e.getOznaka(), e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integritet(DataIntegrityViolationException e) {
        return problem(409, "KONFLIKT", "Operacija krsi ogranicenje u bazi (duplikat ili povezani podaci)");
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    public ProblemDetail konkurentnost(ConcurrencyFailureException e) {
        return problem(409, "KONFLIKT", "Istovremena izmena, pokusajte ponovo");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail neocekivana(Exception e) {
        LOG.error("Neocekivana greska", e);
        return problem(500, "GRESKA_SERVERA", "Neocekivana greska na serveru");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String poruka = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " " + f.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return handleExceptionInternal(ex, problem(400, "NEVALIDAN_ZAHTEV", poruka),
                headers, HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return handleExceptionInternal(ex,
                problem(400, "NEVALIDAN_ZAHTEV", "Neispravan JSON ili format polja u telu zahteva"),
                headers, HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleNoResourceFoundException(NoResourceFoundException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return handleExceptionInternal(ex,
                problem(404, "NIJE_PRONADJENO", "Resurs nije pronadjen"),
                headers, HttpStatus.NOT_FOUND, request);
    }

    private static ProblemDetail problem(int status, String oznaka, String poruka) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(status), poruka);
        pd.setTitle(oznaka);
        pd.setProperty("greska", oznaka);
        pd.setProperty("poruka", poruka);
        return pd;
    }
}