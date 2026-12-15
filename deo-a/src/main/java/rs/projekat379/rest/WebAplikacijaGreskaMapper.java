package rs.projekat379.rest;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import rs.projekat379.dto.GreskaDto;

@Provider
public class WebAplikacijaGreskaMapper implements ExceptionMapper<WebApplicationException> {

    @Override
    public Response toResponse(WebApplicationException e) {
        int status = e.getResponse().getStatus();
        String oznaka;
        String poruka;
        switch (status) {
            case 404 -> {
                oznaka = "NIJE_PRONADJENO";
                poruka = "Resurs nije pronadjen";
            }
            case 405 -> {
                oznaka = "METODA_NIJE_DOZVOLJENA";
                poruka = "Metoda nije dozvoljena za ovaj resurs";
            }
            case 415 -> {
                oznaka = "NEPODRZAN_TIP_SADRZAJA";
                poruka = "Nepodrzan tip sadrzaja, ocekuje se application/json";
            }
            default -> {
                oznaka = "GRESKA_ZAHTEVA";
                poruka = e.getMessage();
            }
        }
        return Response.status(status)
                .entity(new GreskaDto(status, oznaka, poruka))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}